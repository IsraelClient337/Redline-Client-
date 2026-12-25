using UnityEngine;

namespace LunarisFPS
{
    [DefaultExecutionOrder(100)]
    public sealed class LunarisSceneWiring : MonoBehaviour
    {
        private void Awake()
        {
            MobileFPSInput input = FindObjectOfType<MobileFPSInput>();
            LunarisPlayerController movement = FindObjectOfType<LunarisPlayerController>();
            Camera playerCamera = Camera.main;
            WeaponHitscan weapon = FindObjectOfType<WeaponHitscan>();
            PrototypeWeaponMotion weaponMotion = FindObjectOfType<PrototypeWeaponMotion>();
            LunarisPlayerHealth health = FindObjectOfType<LunarisPlayerHealth>();
            LunarisHudReadout readout = FindObjectOfType<LunarisHudReadout>();

            if (input != null && movement != null && playerCamera != null)
                movement.ConfigureInput(input, playerCamera.transform.parent != null
                    ? playerCamera.transform.parent : playerCamera.transform);

            if (input != null && weapon != null)
            {
                input.onFire.AddListener(weapon.Fire);
                input.onReload.AddListener(weapon.Reload);
                input.onAimPressed.AddListener(weapon.AimDown);
                input.onAimReleased.AddListener(weapon.AimUp);
                if (weaponMotion != null)\n                    input.onInspect.AddListener(weaponMotion.Inspect);\n                if (weaponMotion != null)\n                    weapon.ShotFired += weaponMotion.Fire;\n                if (weaponMotion != null)\n                    weapon.ReloadStarted += weaponMotion.Reload;
            }

            if (input != null && movement != null)
            {
                input.onJump.AddListener(movement.Jump);
                input.onCrouch.AddListener(movement.ToggleCrouch);
            }

            if (readout != null)
                readout.Configure(weapon, health, FindHudText("Ammo Readout"), FindHudText("Health Readout"));

            if (playerCamera != null)
                foreach (SimpleBotBrain bot in FindObjectsOfType<SimpleBotBrain>())
                    bot.SetTarget(playerCamera.transform);
        }

        private static UnityEngine.UI.Text FindHudText(string objectName)
        {
            GameObject found = GameObject.Find(objectName);
            return found != null ? found.GetComponent<UnityEngine.UI.Text>() : null;
        }
    }
}