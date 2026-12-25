using UnityEngine;

namespace LunarisFPS
{
    /// <summary>
    /// Drives weapon animation states through Animator triggers.
    /// Actual animation clips and weapon rigs are supplied separately.
    /// </summary>
    [RequireComponent(typeof(Animator))]
    public sealed class WeaponAnimationController : MonoBehaviour
    {
        private static readonly int ReloadHash = Animator.StringToHash("Reload");
        private static readonly int InspectHash = Animator.StringToHash("Inspect");
        private static readonly int FireHash = Animator.StringToHash("Fire");
        private static readonly int SwitchHash = Animator.StringToHash("Switch");
        private static readonly int AimOnHash = Animator.StringToHash("AimOn");
        private static readonly int AimOffHash = Animator.StringToHash("AimOff");

        [SerializeField] private float reloadLockSeconds = 1.5f;
        [SerializeField] private float inspectLockSeconds = 2.0f;

        private Animator animator;
        private float actionLockedUntil;
        private bool aiming;

        public bool IsBusy => Time.time < actionLockedUntil;

        private void Awake() => animator = GetComponent<Animator>();

        public bool TryReload()
        {
            if (IsBusy) return false;
            animator.ResetTrigger(InspectHash);
            animator.SetTrigger(ReloadHash);
            actionLockedUntil = Time.time + reloadLockSeconds;
            return true;
        }

        public bool TryInspect()
        {
            if (IsBusy) return false;
            animator.SetTrigger(InspectHash);
            actionLockedUntil = Time.time + inspectLockSeconds;
            return true;
        }

        public void PlayFire()
        {
            if (!IsBusy) animator.SetTrigger(FireHash);
        }

        public void PlaySwitch()
        {
            animator.SetTrigger(SwitchHash);
            actionLockedUntil = Time.time + 0.35f;
        }

        public void SetAiming(bool enabled)
        {
            if (aiming == enabled) return;
            aiming = enabled;
            animator.SetTrigger(enabled ? AimOnHash : AimOffHash);
        }
    }
}
