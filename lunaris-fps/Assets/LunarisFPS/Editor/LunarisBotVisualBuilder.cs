#if UNITY_EDITOR
using UnityEngine;
using UnityEditor;

namespace LunarisFPS.Editor
{
    public static class LunarisBotVisualBuilder
    {
        public static void Build(Transform root, bool counterTerrorist)
        {
            Color uniformColor = counterTerrorist
                ? new Color(0.12f, 0.20f, 0.28f)
                : new Color(0.34f, 0.30f, 0.22f);
            Material uniform = Make("Bot Uniform", uniformColor, 0.02f);
            Material armor = Make("Bot Armor", new Color(0.09f, 0.11f, 0.12f), 0.35f);
            Material helmet = Make("Bot Helmet", counterTerrorist
                ? new Color(0.08f, 0.14f, 0.20f) : new Color(0.28f, 0.25f, 0.18f), 0.18f);
            Material skin = Make("Bot Face", new Color(0.48f, 0.34f, 0.25f), 0f);
            Material boots = Make("Bot Boots", new Color(0.07f, 0.075f, 0.07f), 0.05f);
            Material accent = Make("Bot Team Mark", counterTerrorist
                ? new Color(0.18f, 0.48f, 0.78f) : new Color(0.72f, 0.34f, 0.12f), 0.2f);
            Material webbing = Make("Bot Tactical Webbing", new Color(0.055f, 0.065f, 0.06f), 0.08f);
            Material pouch = Make("Bot Utility Pouches", counterTerrorist
                ? new Color(0.16f, 0.20f, 0.22f) : new Color(0.24f, 0.21f, 0.16f), 0.04f);
            Material visor = Make("Bot Visor Glass", new Color(0.025f, 0.07f, 0.09f), 0.72f);

            Part(root, "Torso", PrimitiveType.Capsule, new Vector3(0f, 1.12f, 0f),
                new Vector3(0.48f, 0.43f, 0.28f), uniform);
            Part(root, "Armored Vest", PrimitiveType.Cube, new Vector3(0f, 1.18f, -0.015f),
                new Vector3(0.48f, 0.48f, 0.30f), armor);
            Part(root, "Chest Plate", PrimitiveType.Cube, new Vector3(0f, 1.25f, 0.145f),
                new Vector3(0.34f, 0.28f, 0.025f), uniform);
            Part(root, "Team Patch", PrimitiveType.Cube, new Vector3(0.16f, 1.38f, 0.17f),
                new Vector3(0.09f, 0.09f, 0.025f), accent);
            Part(root, "Tactical Backpack", PrimitiveType.Cube, new Vector3(0f, 1.18f, -0.19f),
                new Vector3(0.36f, 0.42f, 0.16f), pouch);
            Part(root, "Chest Webbing", PrimitiveType.Cube, new Vector3(0f, 1.03f, 0.17f),
                new Vector3(0.43f, 0.055f, 0.035f), webbing);
            Part(root, "Chest Pouch Left", PrimitiveType.Cube, new Vector3(-0.13f, 1.12f, 0.18f),
                new Vector3(0.12f, 0.14f, 0.075f), pouch);
            Part(root, "Chest Pouch Center", PrimitiveType.Cube, new Vector3(0f, 1.12f, 0.18f),
                new Vector3(0.12f, 0.14f, 0.075f), pouch);
            Part(root, "Chest Pouch Right", PrimitiveType.Cube, new Vector3(0.13f, 1.12f, 0.18f),
                new Vector3(0.12f, 0.14f, 0.075f), pouch);
            Part(root, "Utility Belt", PrimitiveType.Cube, new Vector3(0f, 0.91f, 0.015f),
                new Vector3(0.43f, 0.07f, 0.31f), webbing);
            Part(root, "Left Knee Pad", PrimitiveType.Cube, new Vector3(-0.13f, 0.43f, 0.105f),
                new Vector3(0.17f, 0.16f, 0.07f), armor);
            Part(root, "Right Knee Pad", PrimitiveType.Cube, new Vector3(0.13f, 0.43f, 0.105f),
                new Vector3(0.17f, 0.16f, 0.07f), armor);
            Part(root, "Radio", PrimitiveType.Cube, new Vector3(-0.25f, 1.26f, -0.08f),
                new Vector3(0.09f, 0.17f, 0.07f), webbing);
            Part(root, "Radio Antenna", PrimitiveType.Cylinder, new Vector3(-0.27f, 1.38f, -0.08f),
                new Vector3(0.012f, 0.08f, 0.012f), armor);
            Part(root, "Helmet Visor Lens", PrimitiveType.Cube, new Vector3(0f, 1.79f, 0.165f),
                new Vector3(0.20f, 0.035f, 0.018f), visor);
            Part(root, "Head", PrimitiveType.Sphere, new Vector3(0f, 1.73f, 0.015f),
                new Vector3(0.25f, 0.29f, 0.24f), skin);
            Part(root, "Helmet", PrimitiveType.Sphere, new Vector3(0f, 1.84f, 0f),
                new Vector3(0.29f, 0.20f, 0.28f), helmet);
            Part(root, "Helmet Visor", PrimitiveType.Cube, new Vector3(0f, 1.80f, 0.14f),
                new Vector3(0.22f, 0.045f, 0.035f), armor);
            Part(root, "Left Shoulder", PrimitiveType.Sphere, new Vector3(-0.29f, 1.35f, 0f),
                new Vector3(0.22f, 0.22f, 0.22f), uniform);
            Part(root, "Right Shoulder", PrimitiveType.Sphere, new Vector3(0.29f, 1.35f, 0f),
                new Vector3(0.22f, 0.22f, 0.22f), uniform);
            Part(root, "Left Arm", PrimitiveType.Capsule, new Vector3(-0.34f, 1.04f, 0.07f),
                new Vector3(0.15f, 0.34f, 0.15f), uniform, Quaternion.Euler(0f, 0f, -12f));
            Part(root, "Right Arm", PrimitiveType.Capsule, new Vector3(0.34f, 1.04f, 0.07f),
                new Vector3(0.15f, 0.34f, 0.15f), uniform, Quaternion.Euler(0f, 0f, 12f));
            Part(root, "Left Glove", PrimitiveType.Sphere, new Vector3(-0.31f, 0.83f, 0.18f),
                new Vector3(0.14f, 0.11f, 0.14f), armor);
            Part(root, "Right Glove", PrimitiveType.Sphere, new Vector3(0.31f, 0.83f, 0.18f),
                new Vector3(0.14f, 0.11f, 0.14f), armor);
            Part(root, "Left Leg", PrimitiveType.Capsule, new Vector3(-0.13f, 0.42f, 0f),
                new Vector3(0.19f, 0.40f, 0.20f), uniform);
            Part(root, "Right Leg", PrimitiveType.Capsule, new Vector3(0.13f, 0.42f, 0f),
                new Vector3(0.19f, 0.40f, 0.20f), uniform);
            Part(root, "Left Boot", PrimitiveType.Cube, new Vector3(-0.13f, 0.10f, 0.07f),
                new Vector3(0.21f, 0.16f, 0.34f), boots);
            Part(root, "Right Boot", PrimitiveType.Cube, new Vector3(0.13f, 0.10f, 0.07f),
                new Vector3(0.21f, 0.16f, 0.34f), boots);
            Part(root, "Left Boot Sole", PrimitiveType.Cube, new Vector3(-0.13f, 0.035f, 0.07f),
                new Vector3(0.22f, 0.045f, 0.35f), webbing);
            Part(root, "Right Boot Sole", PrimitiveType.Cube, new Vector3(0.13f, 0.035f, 0.07f),
                new Vector3(0.22f, 0.045f, 0.35f), webbing);
        }

        private static GameObject Part(Transform parent, string name, PrimitiveType type,
            Vector3 position, Vector3 scale, Material material, Quaternion? rotation = null)
        {
            GameObject obj = GameObject.CreatePrimitive(type);
            obj.name = name;
            obj.transform.SetParent(parent, false);
            obj.transform.localPosition = position;
            obj.transform.localScale = scale;
            if (rotation.HasValue) obj.transform.localRotation = rotation.Value;
            obj.GetComponent<Renderer>().sharedMaterial = material;
            Object.DestroyImmediate(obj.GetComponent<Collider>());
            return obj;
        }

        private static Material Make(string name, Color color, float metallic)
        {
            if (!AssetDatabase.IsValidFolder("Assets/LunarisFPS/Generated"))
                AssetDatabase.CreateFolder("Assets/LunarisFPS", "Generated");
            if (!AssetDatabase.IsValidFolder("Assets/LunarisFPS/Generated/Materials"))
                AssetDatabase.CreateFolder("Assets/LunarisFPS/Generated", "Materials");
            Shader shader = Shader.Find("Universal Render Pipeline/Lit");
            if (shader == null) shader = Shader.Find("Standard");
            string safe = name.Replace("|", "").Replace(" ", "_");
            string path = "Assets/LunarisFPS/Generated/Materials/" + safe + ".mat";
            Material material = AssetDatabase.LoadAssetAtPath<Material>(path);
            if (material == null)
            {
                material = new Material(shader);
                material.name = name;
                AssetDatabase.CreateAsset(material, path);
            }
            material.shader = shader;
            material.color = color;
            if (material.HasProperty("_Metallic")) material.SetFloat("_Metallic", metallic);
            if (material.HasProperty("_Smoothness")) material.SetFloat("_Smoothness", 0.22f);
            EditorUtility.SetDirty(material);
            return material;
        }
    }
}
#endif
