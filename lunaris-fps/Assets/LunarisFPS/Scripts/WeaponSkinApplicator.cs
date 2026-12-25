using UnityEngine;

namespace LunarisFPS
{
    public sealed class WeaponSkinApplicator : MonoBehaviour
    {
        [SerializeField] private string weaponId = "ak47";
        [SerializeField] private Renderer[] skinRenderers;
        [SerializeField] private Renderer[] skinAccentRenderers;
        [SerializeField] private LunarisProfile profile;
        [SerializeField] private string colorProperty = "_BaseColor";

        private MaterialPropertyBlock block;

        private void Awake()
        {
            block = new MaterialPropertyBlock();
        }

        private void Start()
        {
            if (profile == null) profile = FindObjectOfType<LunarisProfile>();
            ApplyEquippedSkin();
        }

        public bool ApplySkin(string cosmeticId)
        {
            CosmeticItem item = CosmeticsCatalog.Find(cosmeticId);
            if (item == null || item.weaponId != weaponId || profile == null || !profile.Owns(cosmeticId))
                return false;
            profile.Equip(weaponId, cosmeticId);
            Apply(item);
            return true;
        }

        public void ApplyEquippedSkin()
        {
            if (profile == null) return;
            CosmeticItem item = CosmeticsCatalog.Find(profile.GetEquipped(weaponId));
            if (item != null) Apply(item);
        }

        private void Apply(CosmeticItem item)
        {
            ApplyPalette(skinRenderers, item.tint, 0.18f);
            ApplyPalette(skinAccentRenderers, Color.Lerp(item.tint, Color.white, 0.28f), 0.05f);
        }

        private void ApplyPalette(Renderer[] targets, Color tint, float variation)
        {
            if (targets == null) return;
            int primary = Shader.PropertyToID(colorProperty);
            int standard = Shader.PropertyToID("_Color");
            foreach (Renderer target in targets)
            {
                if (target == null) continue;
                Color partColor = tint;
                string partName = target.gameObject.name.ToLowerInvariant();
                if (partName.Contains("magazine") || partName.Contains("grip"))
                    partColor = Color.Lerp(tint, Color.black, 0.24f);
                else if (partName.Contains("stock"))
                    partColor = Color.Lerp(tint, Color.white, variation);
                target.GetPropertyBlock(block);
                block.SetColor(primary, partColor);
                block.SetColor(standard, partColor);
                target.SetPropertyBlock(block);
            }
        }
    }
}