using UnityEngine;

namespace LunarisFPS
{
    [RequireComponent(typeof(CharacterController))]
    public sealed class SimpleBotBrain : MonoBehaviour
    {
        [SerializeField] private Transform target;
        [SerializeField] private float moveSpeed = 2.8f;
        [SerializeField] private float stopDistance = 8f;
        [SerializeField] private float attackDistance = 18f;
        [SerializeField] private float damage = 8f;
        [SerializeField] private float shotsPerSecond = 1.2f;
        [SerializeField] private float turnSpeed = 6f;
        [SerializeField] private float gravity = -18f;
        [SerializeField] private LayerMask lineOfSightMask = ~0;
        [SerializeField] private TargetHealth health;

        private CharacterController controller;
        private float verticalSpeed;
        private float nextAttack;

        private void Awake()
        {
            controller = GetComponent<CharacterController>();
            if (health == null) health = GetComponent<TargetHealth>();
        }

        private void Start()
        {
            if (target == null && Camera.main != null) target = Camera.main.transform;
        }

        private void Update()
        {
            if (target == null || health == null || health.CurrentHealth <= 0f) return;
            Vector3 flat = target.position - transform.position;
            flat.y = 0f;
            float distance = flat.magnitude;
            if (distance > 0.01f)
            {
                Quaternion desired = Quaternion.LookRotation(flat.normalized);
                transform.rotation = Quaternion.Slerp(transform.rotation, desired, turnSpeed * Time.deltaTime);
            }

            if (distance > stopDistance)
                controller.Move(transform.forward * (moveSpeed * Time.deltaTime));

            if (controller.isGrounded && verticalSpeed < 0f) verticalSpeed = -2f;
            verticalSpeed += gravity * Time.deltaTime;
            controller.Move(Vector3.up * (verticalSpeed * Time.deltaTime));

            if (distance <= attackDistance && Time.time >= nextAttack && HasLineOfSight())
            {
                nextAttack = Time.time + 1f / Mathf.Max(0.1f, shotsPerSecond);
                LunarisPlayerHealth playerHealth = target.GetComponentInParent<LunarisPlayerHealth>();
                if (playerHealth != null) playerHealth.ApplyDamage(damage);
            }
        }

        private bool HasLineOfSight()
        {
            Vector3 origin = transform.position + Vector3.up * 1.4f;
            Vector3 destination = target.position;
            Vector3 direction = destination - origin;
            RaycastHit[] hits = Physics.RaycastAll(origin, direction.normalized,
                direction.magnitude, lineOfSightMask, QueryTriggerInteraction.Ignore);
            System.Array.Sort(hits, (a, b) => a.distance.CompareTo(b.distance));
            foreach (RaycastHit hit in hits)
            {
                if (hit.transform == transform || hit.transform.IsChildOf(transform)) continue;
                Transform playerRoot = target.root;
                return hit.transform == playerRoot || hit.transform.IsChildOf(playerRoot);
            }
            return true;
        }

        public void SetTarget(Transform value) => target = value;
    }
}