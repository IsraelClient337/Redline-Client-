using UnityEngine;
using UnityEngine.Events;
using UnityEngine.EventSystems;

namespace LunarisFPS
{
    /// <summary>
    /// Touch input adapter for a mobile FPS Canvas.
    /// Attach this component to a scene object, then connect the UI regions
    /// through the Inspector. Movement and look values are normalized.
    /// </summary>
    public sealed class MobileFPSInput : MonoBehaviour
    {
        [Header("Look")]
        [SerializeField] private float lookSensitivity = 0.12f;
        [SerializeField] private bool invertLookY;

        [Header("Actions")]
        public UnityEvent onFire;
        public UnityEvent onAimPressed;
        public UnityEvent onAimReleased;
        public UnityEvent onJump;
        public UnityEvent onCrouch;
        public UnityEvent onReload;
        public UnityEvent onInspect;
        public UnityEvent onSwitchWeapon;

        public Vector2 Move { get; private set; }
        public Vector2 LookDelta { get; private set; }
        public bool IsFiring { get; private set; }
        public bool IsAiming { get; private set; }

        private int moveFingerId = -1;
        private int lookFingerId = -1;
        private Vector2 moveOrigin;
        private Vector2 moveCurrent;
        private Vector2 previousLookPosition;

        public void BeginMove(PointerEventData eventData)
        {
            moveFingerId = eventData.pointerId;
            moveOrigin = eventData.position;
            moveCurrent = eventData.position;
            UpdateMove();
        }

        public void DragMove(PointerEventData eventData)
        {
            if (eventData.pointerId != moveFingerId) return;
            moveCurrent = eventData.position;
            UpdateMove();
        }

        public void EndMove(PointerEventData eventData)
        {
            if (eventData.pointerId != moveFingerId) return;
            moveFingerId = -1;
            Move = Vector2.zero;
        }

        public void BeginLook(PointerEventData eventData)
        {
            lookFingerId = eventData.pointerId;
            previousLookPosition = eventData.position;
        }

        public void DragLook(PointerEventData eventData)
        {
            if (eventData.pointerId != lookFingerId) return;
            Vector2 delta = (eventData.position - previousLookPosition) * lookSensitivity;
            if (invertLookY) delta.y = -delta.y;
            LookDelta = delta;
            previousLookPosition = eventData.position;
        }

        public void EndLook(PointerEventData eventData)
        {
            if (eventData.pointerId != lookFingerId) return;
            lookFingerId = -1;
        }

        private void LateUpdate()
        {
            // Consumers read the delta once per frame; do not accumulate stale touch motion.
            if (lookFingerId == -1) LookDelta = Vector2.zero;
        }

        private void UpdateMove()
        {
            Vector2 delta = moveCurrent - moveOrigin;
            Move = Vector2.ClampMagnitude(delta / 110f, 1f);
        }

        public void FireDown()
        {
            IsFiring = true;
            onFire?.Invoke();
        }

        public void FireUp() => IsFiring = false;

        public void AimDown()
        {
            IsAiming = true;
            onAimPressed?.Invoke();
        }

        public void AimUp()
        {
            IsAiming = false;
            onAimReleased?.Invoke();
        }

        public void Jump() => onJump?.Invoke();
        public void Crouch() => onCrouch?.Invoke();
        public void Reload() => onReload?.Invoke();
        public void Inspect() => onInspect?.Invoke();
        public void SwitchWeapon() => onSwitchWeapon?.Invoke();

        public void SetLookSensitivity(float value)
        {
            lookSensitivity = Mathf.Clamp(value, 0.02f, 0.5f);
        }
    }

    /// <summary>Attach to a UI joystick area and forward EventSystem callbacks.</summary>
    public sealed class MobileMoveTouchArea : MonoBehaviour, IPointerDownHandler, IDragHandler, IPointerUpHandler
    {
        [SerializeField] private MobileFPSInput input;
        public void OnPointerDown(PointerEventData eventData) => input?.BeginMove(eventData);
        public void OnDrag(PointerEventData eventData) => input?.DragMove(eventData);
        public void OnPointerUp(PointerEventData eventData) => input?.EndMove(eventData);
    }

    /// <summary>Attach to the right-side look panel.</summary>
    public sealed class MobileLookTouchArea : MonoBehaviour, IPointerDownHandler, IDragHandler, IPointerUpHandler
    {
        [SerializeField] private MobileFPSInput input;
        public void OnPointerDown(PointerEventData eventData) => input?.BeginLook(eventData);
        public void OnDrag(PointerEventData eventData) => input?.DragLook(eventData);
        public void OnPointerUp(PointerEventData eventData) => input?.EndLook(eventData);
    }
}
