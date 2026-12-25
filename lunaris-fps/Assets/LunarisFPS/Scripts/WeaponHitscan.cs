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
        [SerializeField] private MatchSessionController matchSession;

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

        [SerializeField] private float hipFieldOfView = 70f;
        [SerializeField] private float aimFieldOfView = 52f;
        [SerializeField] private float aimTransitionSpeed = 12f;
        [SerializeField, Range(0f, 8f)] private float hipSpreadDegrees = 1.25f;
        [SerializeField, Range(0f, 4f)] private float aimSpreadDegrees = 0.18f;

        private float nextShotTime;
        private bool isAiming;

        public void Configure(Camera cameraReference)
        {
            aimCamera = cameraReference;
        }

        private void Awake()
        {
            AmmoInMagazine = magazineSize;
            if (aimCamera == null) aimCamera = Camera.main;
            if (matchSession == null) matchSession = FindObjectOfType<MatchSessionController>();
            if (aimCamera != null) hipFieldOfView = aimCamera.fieldOfView;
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

            if (aimCamera != null)
            {
                float spread = isAiming ? aimSpreadDegrees : hipSpreadDegrees;
                Vector2 random = UnityEngine.Random.insideUnitCircle * spread;
                Vector3 direction = Quaternion.Euler(-random.y, random.x, 0f) * aimCamera.transform.forward;
                if (Physics.Raycast(aimCamera.transform.position,
                    direction, out RaycastHit hit, range, hitMask,
                    QueryTriggerInteraction.Ignore))
                {
                    TargetHealth target = hit.collider.GetComponentInParent<TargetHealth>();
                    if (target != null)
                    {
                        bool wasAlive = target.CurrentHealth > 0f;
                        target.ApplyDamage(damage);
                        if (wasAlive && target.CurrentHealth <= 0f)
                        {
                            if (matchSession == null)
                                matchSession = FindObjectOfType<MatchSessionController>();
                            matchSession?.RegisterPlayerKill();
                        }
                    }
                }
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

        private void Update()
        {
            if (aimCamera == null) return;
            float targetFov = isAiming ? aimFieldOfView : hipFieldOfView;
            aimCamera.fieldOfView = Mathf.Lerp(aimCamera.fieldOfView, targetFov,
                aimTransitionSpeed * Time.deltaTime);
        }

        private void NotifyAmmo() => AmmoChanged?.Invoke(AmmoInMagazine, reserveAmmo);
    }
}
