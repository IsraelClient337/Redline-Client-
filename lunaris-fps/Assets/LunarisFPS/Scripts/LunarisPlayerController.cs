using UnityEngine;

namespace LunarisFPS
{
    [RequireComponent(typeof(CharacterController))]
    public sealed class LunarisPlayerController : MonoBehaviour
    {
        [SerializeField] private MobileFPSInput input;
        [SerializeField] private Transform cameraPivot;
        [SerializeField] private float moveSpeed = 4.8f;
        [SerializeField] private float crouchSpeed = 2.2f;
        [SerializeField] private float jumpHeight = 1.05f;
        [SerializeField] private float gravity = -22f;
        [SerializeField] private float lookSensitivity = 1.8f;
        [SerializeField, Range(35f, 89f)] private float maxLookAngle =  80f;

        private CharacterController controller;
        private float verticalVelocity;
        private float pitch;
        private bool crouching;
        private float standingHeight;
        private Vector3 standingCenter;

        public void ConfigureInput(MobileFPSInput mobileInput, Transform pivot)\n        {\n            input = mobileInput;\n            cameraPivot = pivot;\n        }\n\n        private void Awake()
        {
            controller = GetComponent<CharacterController>();
            standingHeight = controller.height;
            standingCenter = controller.center;
            if (cameraPivot == null && Camera.main != null)
                cameraPivot = Camera.main.transform;
        }

        private void Update()
        {
            if (input == null || cameraPivot == null) return;
            Vector2 look = input.ConsumeLookDelta();
            transform.Rotate(Vector3.up, look.x * lookSensitivity, Space.World);
            pitch = Mathf.Clamp(pitch - look.y * lookSensitivity, -maxLookAngle, maxLookAngle);
            cameraPivot.localRotation = Quaternion.Euler(pitch, 0f, 0f);

            Vector3 planar = transform.right * input.Move.x + transform.forward * input.Move.y;
            float speed = crouching ? crouchSpeed : moveSpeed;
            controller.Move(planar * (speed * Time.deltaTime));

            if (controller.isGrounded && verticalVelocity < 0f) verticalVelocity = -2f;
            verticalVelocity += gravity * Time.deltaTime;
            controller.Move(Vector3.up * (verticalVelocity * Time.deltaTime));
        }

        public void Jump()
        {
            if (controller.isGrounded && !crouching)
                verticalVelocity = Mathf.Sqrt(jumpHeight * -2f * gravity);
        }

        public void ToggleCrouch()
        {
            crouching = !crouching;
            controller.height = crouching ? standingHeight * 0.58f : standingHeight;
            controller.center = crouching ? standingCenter * 0.58f : standingCenter;
        }

        public void SetMoveSpeed(float value) => moveSpeed = Mathf.Clamp(value, 1f, 9f);
        public void SetLookSensitivity(float value) => lookSensitivity = Mathf.Clamp(value, 0.2f, 5f);
    }
}