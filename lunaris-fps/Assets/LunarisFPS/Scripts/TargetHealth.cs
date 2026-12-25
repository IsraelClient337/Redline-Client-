using UnityEngine;
using UnityEngine.Events;

namespace LunarisFPS
{
    public sealed class TargetHealth : MonoBehaviour
    {
        [SerializeField] private float maxHealth = 100f;
        [SerializeField] private bool respawnOnDeath = true;
        [SerializeField] private float respawnDelay = 2f;
        [SerializeField] private UnityEvent onDamaged;
        [SerializeField] private UnityEvent onDestroyed;

        public float CurrentHealth { get; private set; }
        private Vector3 spawnPosition;
        private Quaternion spawnRotation;
        private Collider[] colliders;
        private Renderer[] renderers;
        private bool dead;

        private void Awake()
        {
            CurrentHealth = maxHealth;
            spawnPosition = transform.position;
            spawnRotation = transform.rotation;
            colliders = GetComponentsInChildren<Collider>();
            renderers = GetComponentsInChildren<Renderer>();
        }

        public void ApplyDamage(float amount)
        {
            if (dead || amount <= 0f) return;
            CurrentHealth = Mathf.Max(0f, CurrentHealth - amount);
            onDamaged?.Invoke();
            if (CurrentHealth <= 0f) Die();
        }

        private void Die()
        {
            dead = true;
            onDestroyed?.Invoke();
            SetVisible(false);
            if (respawnOnDeath) Invoke(nameof(Respawn), respawnDelay);
        }

        private void Respawn()
        {
            transform.SetPositionAndRotation(spawnPosition, spawnRotation);
            CurrentHealth = maxHealth;
            dead = false;
            SetVisible(true);
        }

        private void SetVisible(bool visible)
        {
            foreach (Collider item in colliders) item.enabled = visible;
            foreach (Renderer item in renderers) item.enabled = visible;
        }
    }
}