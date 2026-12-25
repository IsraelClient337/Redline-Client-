using System.Collections.Generic;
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

        private static readonly Dictionary<string, Texture2D> SkinTextures =
            new Dictionary<string, Texture2D>();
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
            Texture2D pattern = GetOrCreatePattern(item);
            ApplyPalette(skinRenderers, pattern, 0.18f);
            ApplyPalette(skinAccentRenderers, pattern, 0.05f);
        }

        private void ApplyPalette(Renderer[] targets, Texture2D pattern, float variation)
        {
            if (targets == null) return;
            int primary = Shader.PropertyToID(colorProperty);
            int standard = Shader.PropertyToID("_Color");
            int baseMap = Shader.PropertyToID("_BaseMap");
            int mainTex = Shader.PropertyToID("_MainTex");
            foreach (Renderer target in targets)
            {
                if (target == null) continue;
                Color partColor = Color.white;
                string partName = target.gameObject.name.ToLowerInvariant();
                if (partName.Contains("magazine") || partName.Contains("grip"))
                    partColor = Color.Lerp(Color.white, Color.black, 0.20f);
                else if (partName.Contains("stock"))
                    partColor = Color.Lerp(Color.white, new Color(0.82f, 0.86f, 0.9f), variation);
                target.GetPropertyBlock(block);
                block.SetColor(primary, partColor);
                block.SetColor(standard, partColor);
                block.SetTexture(baseMap, pattern);
                block.SetTexture(mainTex, pattern);
                target.SetPropertyBlock(block);
            }
        }

        private static Texture2D GetOrCreatePattern(CosmeticItem item)
        {
            Texture2D cached;
            if (SkinTextures.TryGetValue(item.id, out cached) && cached != null)
                return cached;

            const int size = 256;
            int seed = 17;
            foreach (char character in item.id)
                seed = unchecked(seed * 31 + character);
            float offset = Mathf.Abs(seed % 10000) * 0.001f;
            Color dark = Color.Lerp(item.tint, new Color(0.018f, 0.025f, 0.035f), 0.72f);
            Color mid = item.tint;
            Color bright = Color.Lerp(item.tint, Color.white, 0.58f);
            Texture2D texture = new Texture2D(size, size, TextureFormat.RGB24, true, false);
            texture.name = "Lunaris Skin Pattern - " + item.displayName;
            texture.wrapMode = TextureWrapMode.Repeat;
            texture.filterMode = FilterMode.Bilinear;
            Color[] pixels = new Color[size * size];
            string id = item.id.ToLowerInvariant();

            for (int y = 0; y < size; y++)
            {
                for (int x = 0; x < size; x++)
                {
                    float u = x / (float)size;
                    float v = y / (float)size;
                    float broad = Mathf.PerlinNoise(offset + u * 7f, offset + v * 7f);
                    float fine = Mathf.PerlinNoise(offset + u * 29f, offset + v * 29f);
                    float diagonal = Mathf.Abs(Mathf.Repeat(u * 7.5f + v * 4.5f + offset, 1f) - 0.5f);
                    float gridX = Mathf.Abs(Mathf.Repeat(u * 10f + offset, 1f) - 0.5f);
                    float gridY = Mathf.Abs(Mathf.Repeat(v * 10f + offset, 1f) - 0.5f);
                    Color pixel = Color.Lerp(dark, mid, Mathf.Clamp01(0.25f + broad * 0.75f));

                    if (id.Contains("neon") || id.Contains("circuit"))
                    {
                        if (gridX < 0.025f || gridY < 0.025f || diagonal < 0.018f)
                            pixel = bright;
                        else if (fine > 0.72f) pixel = Color.Lerp(pixel, bright, 0.45f);
                    }
                    else if (id.Contains("crimson") || id.Contains("blood") || id.Contains("ruby"))
                    {
                        if (diagonal < 0.075f) pixel = bright;
                        else if (fine > 0.62f) pixel = dark;
                    }
                    else if (id.Contains("gold") || id.Contains("solar"))
                    {
                        if (diagonal < 0.055f || gridX < 0.018f)
                            pixel = bright;
                        else if (broad < 0.34f) pixel = dark;
                    }
                    else if (id.Contains("frost") || id.Contains("ice") || id.Contains("polar"))
                    {
                        pixel = Color.Lerp(bright, mid, broad * 0.72f);
                        if (fine > 0.78f) pixel = Color.white;
                    }
                    else
                    {
                        float camo = Mathf.PerlinNoise(offset + u * 13f, offset + v * 13f);
                        if (camo < 0.34f) pixel = dark;
                        else if (camo > 0.70f) pixel = bright;
                    }

                    pixels[y * size + x] = pixel;
                }
            }

            texture.SetPixels(pixels);
            texture.Apply(true, true);
            SkinTextures[item.id] = texture;
            return texture;
        }
    }
}