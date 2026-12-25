using UnityEngine;

namespace LunarisFPS
{
    public sealed class WeaponSkinApplicator : MonoBehaviour
    {
        [SerializeField] private string weaponId = "ak47";
        [SerializeField] private Renderer[] skinRenderers;
        [SerializeField] private LunarisProfile profile;
        [SerializeField] private string colorProperty = "_BaseColor";

        private MaterialPropertyBlock block;

        private void Awake()
        {
            block = new MaterialPropertyBlock();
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
            if (skinRenderers == null) return;
            int property = Shader.PropertyToID(colorProperty);
            foreach (Renderer target in skinRenderers)
            {
                if (target == null) continue;
                target.GetPropertyBlock(block);
                block.SetColor(property, item.tint);
                target.SetPropertyBlock(block);
            }
        }
    }
}