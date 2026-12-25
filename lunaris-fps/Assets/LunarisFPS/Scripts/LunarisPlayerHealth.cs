using System;
using UnityEngine;

namespace LunarisFPS
{
    public sealed class LunarisPlayerHealth : MonoBehaviour
    {
        [SerializeField] private float maxHealth = 100f;
        public float CurrentHealth { get; private set; }
        public event Action<float, float> HealthChanged;
        public event Action Died;

        private void Awake() => CurrentHealth = maxHealth;

        public void ApplyDamage(float amount)
        {
            if (amount <= 0f || CurrentHealth <= 0f) return;
            CurrentHealth = Mathf.Max(0f, CurrentHealth - amount);
            HealthChanged?.Invoke(CurrentHealth, maxHealth);
            if (CurrentHealth <= 0f) Died?.Invoke();
        }

        public void RestoreFullHealth()
        {
            CurrentHealth = maxHealth;
            HealthChanged?.Invoke(CurrentHealth, maxHealth);
        }
    }
}