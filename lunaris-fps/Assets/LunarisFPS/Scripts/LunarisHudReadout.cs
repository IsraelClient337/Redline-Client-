using UnityEngine;
using UnityEngine.UI;

namespace LunarisFPS
{
    public sealed class LunarisHudReadout : MonoBehaviour
    {
        private WeaponHitscan weapon;
        private LunarisPlayerHealth health;
        private Text ammoText;
        private Text healthText;

        public void Configure(WeaponHitscan weaponRef, LunarisPlayerHealth healthRef,
            Text ammoLabel, Text healthLabel)
        {
            Unsubscribe();
            weapon = weaponRef;
            health = healthRef;
            ammoText = ammoLabel;
            healthText = healthLabel;
            Subscribe();
            RefreshAmmo(weapon != null ? weapon.AmmoInMagazine : 0, weapon != null ? weapon.ReserveAmmo : 0);
            RefreshHealth(health != null ? health.CurrentHealth : 0f, 100f);
        }

        private void OnEnable() => Subscribe();
        private void OnDisable() => Unsubscribe();

        private void Subscribe()
        {
            if (weapon != null) weapon.AmmoChanged += RefreshAmmo;
            if (health != null) health.HealthChanged += RefreshHealth;
        }

        private void Unsubscribe()
        {
            if (weapon != null) weapon.AmmoChanged -= RefreshAmmo;
            if (health != null) health.HealthChanged -= RefreshHealth;
        }

        private void RefreshAmmo(int magazine, int reserve)
        {
            if (ammoText != null) ammoText.text = magazine + " / " + reserve;
        }

        private void RefreshHealth(float current, float maximum)
        {
            if (healthText != null) healthText.text = "HP " + Mathf.CeilToInt(current);
        }
    }
}