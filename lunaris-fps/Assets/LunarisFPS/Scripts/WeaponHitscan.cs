using System;
using System.Collections;
using UnityEngine;

namespace LunarisFPS
{
    public sealed class WeaponHitscan : MonoBehaviour
    {
        [Header("References")]
        [SerializeField] private Camera aimCamera;
        [SerializeField] private WeaponAnimationController animations;
        [SerializeField] private ParticleSystem muzzleFlash;
        [SerializeField] private AudioSource shotAudio;

        [Header("Weapon")]
        [SerializeField] private int magazineSize = 30;
        [SerializeField] private int reserveAmmo = 90;
        [SerializeField] private float damage = 24f;
        [SerializeField] private float range = 120f;
        [SerializeField] private float roundsPerMinute = 600f;
        [SerializeField] private float reloadSeconds = 1.65f;
        [SerializeField] private LayerMask hitMask = ~0;

        public int AmmoInMagazine { get; private set; }
        public int ReserveAmmo => reserveAmmo;
        public bool IsReloading { get; private set; }
        public event Action<int, int> AmmoChanged;
        public event Action ShotFired;
        public event Action ReloadStarted;

        private float nextShotTime;

        public void Configure(Camera cameraReference)
        {
            aimCamera = cameraReference;
        }

        private void Awake()
        {
            AmmoInMagazine = magazineSize;
            if (aimCamera == null) aimCamera = Camera.main;
            NotifyAmmo();
        }

        public void Fire()
        {
            if (IsReloading || Time.time < nextShotTime) return;
            if (AmmoInMagazine <= 0) { Reload(); return; }
            nextShotTime = Time.time + 60f / Mathf.Max(1f, roundsPerMinute);
            AmmoInMagazine--;
            if (animations != null) animations.PlayFire();
            if (muzzleFlash != null) muzzleFlash.Play();
            if (shotAudio != null) shotAudio.Play();
            ShotFired?.Invoke();

            if (aimCamera != null && Physics.Raycast(aimCamera.transform.position,
                aimCamera.transform.forward, out RaycastHit hit, range, hitMask,
                QueryTriggerInteraction.Ignore))
            {
                TargetHealth target = hit.collider.GetComponentInParent<TargetHealth>();
                if (target != null) target.ApplyDamage(damage);
            }
            NotifyAmmo();
        }

        public void Reload()
        {
            if (!IsReloading && AmmoInMagazine < magazineSize && reserveAmmo > 0)
                StartCoroutine(ReloadRoutine());
        }

        private IEnumerator ReloadRoutine()
        {
            IsReloading = true;
            ReloadStarted?.Invoke();
            if (animations != null) animations.TryReload();
            yield return new WaitForSeconds(reloadSeconds);
            int needed = magazineSize - AmmoInMagazine;
            int loaded = Mathf.Min(needed, reserveAmmo);
            AmmoInMagazine += loaded;
            reserveAmmo -= loaded;
            IsReloading = false;
            NotifyAmmo();
        }

        public void SetAiming(bool aiming)
        {
            isAiming = aiming;
            if (animations != null) animations.SetAiming(aiming);
        }

        public void AimDown() => SetAiming(true);
        public void AimUp() => SetAiming(false);

        public void AddReserveAmmo(int amount)
        {
            reserveAmmo = Mathf.Max(0, reserveAmmo + amount);
            NotifyAmmo();
        }

        private void NotifyAmmo() => AmmoChanged?.Invoke(AmmoInMagazine, reserveAmmo);
    }
}