#if UNITY_EDITOR
using UnityEditor;
using UnityEngine;

namespace LunarisFPS.Editor
{
    public static class LunarisWeaponViewModelBuilder
    {
        public static GameObject Build(Transform camera, Camera aimCamera)
        {
            Material receiver = Make("Rifle Receiver", new Color(0.075f, 0.09f, 0.10f), 0.72f, 0.62f);
            Material polymer = Make("Rifle Polymer", new Color(0.16f, 0.18f, 0.18f), 0.08f, 0.24f);
            Material steel = Make("Rifle Steel", new Color(0.36f, 0.39f, 0.39f), 0.88f, 0.72f);
            Material red = Make("Rifle Red Detail", new Color(0.62f, 0.08f, 0.055f), 0.3f, 0.5f);
            Material glass = Make("Optic Glass", new Color(0.035f, 0.12f, 0.16f), 0.7f, 0.9f);
            Material glove = Make("Tactical Gloves", new Color(0.12f, 0.15f, 0.13f), 0.0f, 0.22f);
            Material sleeve = Make("Sleeve Fabric", new Color(0.24f, 0.27f, 0.25f), 0.0f, 0.12f);

            GameObject root = new GameObject("Lunaris Rifle Viewmodel");
            root.transform.SetParent(camera, false);
            root.transform.localPosition = new Vector3(0.30f, -0.25f, 0.55f);
            root.transform.localRotation = Quaternion.identity;

            Part(root.transform, "Upper Receiver", PrimitiveType.Cube, new Vector3(0f, 0f, 0f),
                new Vector3(0.19f, 0.15f, 0.40f), receiver);
            Part(root.transform, "Lower Receiver", PrimitiveType.Cube, new Vector3(0f, -0.075f, -0.015f),
                new Vector3(0.17f, 0.09f, 0.31f), polymer);
            Part(root.transform, "Handguard", PrimitiveType.Cube, new Vector3(0f, 0.015f, 0.30f),
                new Vector3(0.17f, 0.13f, 0.34f), polymer);
            Part(root.transform, "Barrel", PrimitiveType.Cylinder, new Vector3(0f, 0.005f, 0.59f),
                new Vector3(0.035f, 0.19f, 0.035f), steel, Quaternion.Euler(90f, 0f, 0f));
            Part(root.transform, "Muzzle Brake", PrimitiveType.Cylinder, new Vector3(0f, 0.005f, 0.78f),
                new Vector3(0.055f, 0.045f, 0.055f), receiver, Quaternion.Euler(90f, 0f, 0f));
            Part(root.transform, "Magazine", PrimitiveType.Cube, new Vector3(0f, -0.20f, 0.015f),
                new Vector3(0.105f, 0.25f, 0.14f), polymer, Quaternion.Euler(-8f, 0f, 0f));
            Part(root.transform, "Pistol Grip", PrimitiveType.Cube, new Vector3(0.015f, -0.19f, -0.105f),
                new Vector3(0.09f, 0.20f, 0.11f), receiver, Quaternion.Euler(-14f, 0f, 0f));
            Part(root.transform, "Stock", PrimitiveType.Cube, new Vector3(0f, -0.015f, -0.30f),
                new Vector3(0.15f, 0.12f, 0.24f), polymer);
            Part(root.transform, "Stock Pad", PrimitiveType.Cube, new Vector3(0f, -0.015f, -0.43f),
                new Vector3(0.16f, 0.13f, 0.045f), receiver);
            Part(root.transform, "Top Rail", PrimitiveType.Cube, new Vector3(0f, 0.09f, 0.12f),
                new Vector3(0.10f, 0.025f, 0.53f), steel);
            Part(root.transform, "Optic Body", PrimitiveType.Cube, new Vector3(0f, 0.19f, 0.03f),
                new Vector3(0.12f, 0.12f, 0.18f), receiver);
            Part(root.transform, "Optic Lens", PrimitiveType.Cylinder, new Vector3(0f, 0.19f, 0.125f),
                new Vector3(0.08f, 0.018f, 0.08f), glass, Quaternion.Euler(90f, 0f, 0f));
            Part(root.transform, "Front Sight", PrimitiveType.Cube, new Vector3(0f, 0.16f, 0.55f),
                new Vector3(0.035f, 0.09f, 0.045f), steel);
            Part(root.transform, "Charging Handle", PrimitiveType.Cube, new Vector3(0.105f, 0.065f, -0.03f),
                new Vector3(0.045f, 0.035f, 0.12f), steel);
            Part(root.transform, "Red Receiver Mark", PrimitiveType.Cube, new Vector3(0.098f, 0.015f, -0.04f),
                new Vector3(0.012f, 0.045f, 0.12f), red);

            Part(root.transform, "Left Forearm Sleeve", PrimitiveType.Capsule, new Vector3(-0.25f, -0.37f, 0.08f),
                new Vector3(0.12f, 0.31f, 0.13f), sleeve, Quaternion.Euler(0f, 0f, -38f));
            Part(root.transform, "Right Forearm Sleeve", PrimitiveType.Capsule, new Vector3(0.24f, -0.36f, -0.10f),
                new Vector3(0.12f, 0.30f, 0.13f), sleeve, Quaternion.Euler(0f, 0f, 38f));
            Part(root.transform, "Left Glove", PrimitiveType.Sphere, new Vector3(-0.13f, -0.19f, 0.30f),
                new Vector3(0.12f, 0.09f, 0.16f), glove);
            Part(root.transform, "Right Glove", PrimitiveType.Sphere, new Vector3(0.11f, -0.15f, -0.03f),
                new Vector3(0.11f, 0.09f, 0.13f), glove);

            WeaponHitscan weapon = root.AddComponent<WeaponHitscan>();
            weapon.Configure(aimCamera);
            root.AddComponent<PrototypeWeaponMotion>();
            return root;
        }

        private static GameObject Part(Transform parent, string name, PrimitiveType type,
            Vector3 position, Vector3 scale, Material material, Quaternion? rotation = null)
        {
            GameObject part = GameObject.CreatePrimitive(type);
            part.name = name;
            part.transform.SetParent(parent, false);
            part.transform.localPosition = position;
            part.transform.localScale = scale;
            if (rotation.HasValue) part.transform.localRotation = rotation.Value;
            Renderer renderer = part.GetComponent<Renderer>();
            renderer.sharedMaterial = material;
            Object.DestroyImmediate(part.GetComponent<Collider>());
            return part;
        }

        private static Material Make(string name, Color color, float metallic, float smoothness)
        {
            Shader shader = Shader.Find("Universal Render Pipeline/Lit");
            if (shader == null) shader = Shader.Find("Standard");
            Material material = new Material(shader);
            material.name = name;
            material.color = color;
            if (material.HasProperty("_Metallic")) material.SetFloat("_Metallic", metallic);
            if (material.HasProperty("_Smoothness")) material.SetFloat("_Smoothness", smoothness);
            return material;
        }
    }
}
#endif
