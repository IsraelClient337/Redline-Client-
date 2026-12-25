#if UNITY_EDITOR
using System.Collections.Generic;
using UnityEditor;
using UnityEngine;

namespace LunarisFPS.Editor
{
    public static class LunarisWeaponViewModelBuilder
    {
        public static GameObject Build(Transform camera, Camera aimCamera)
        {
            Material receiver = Make("Rifle | anodized receiver", new Color(0.075f, 0.085f, 0.09f), 0.82f, 0.72f);
            Material polymer = Make("Rifle | textured polymer", new Color(0.13f, 0.15f, 0.15f), 0.04f, 0.28f);
            Material steel = Make("Rifle | brushed steel", new Color(0.42f, 0.45f, 0.46f), 0.92f, 0.84f);
            Material rubber = Make("Rifle | rubber", new Color(0.045f, 0.05f, 0.05f), 0f, 0.12f);
            Material red = Make("Rifle | red safety detail", new Color(0.68f, 0.075f, 0.045f), 0.28f, 0.55f);
            Material glass = Make("Rifle | optic glass", new Color(0.025f, 0.12f, 0.17f), 0.78f, 0.96f);
            Material glove = Make("Hands | tactical gloves", new Color(0.105f, 0.13f, 0.11f), 0f, 0.2f);
            Material sleeve = Make("Hands | fabric sleeve", new Color(0.20f, 0.23f, 0.21f), 0f, 0.16f);
            Material stitching = Make("Hands | stitching", new Color(0.34f, 0.32f, 0.25f), 0f, 0.18f);

            GameObject root = new GameObject("Lunaris Rifle Viewmodel");
            root.transform.SetParent(camera, false);
            root.transform.localPosition = new Vector3(0.30f, -0.25f, 0.55f);
            root.transform.localRotation = Quaternion.identity;

            var skinBody = new List<Renderer>();
            var skinAccents = new List<Renderer>();

            AddSkinPart(root.transform, skinBody, "Upper Receiver", new Vector3(0f, 0f, 0f),
                new Vector3(0.19f, 0.15f, 0.40f), receiver);
            AddSkinPart(root.transform, skinBody, "Lower Receiver", new Vector3(0f, -0.075f, -0.015f),
                new Vector3(0.17f, 0.09f, 0.31f), polymer);
            AddSkinPart(root.transform, skinBody, "Handguard", new Vector3(0f, 0.015f, 0.30f),
                new Vector3(0.17f, 0.13f, 0.34f), polymer);
            AddSkinPart(root.transform, skinBody, "Magazine", new Vector3(0f, -0.20f, 0.015f),
                new Vector3(0.105f, 0.25f, 0.14f), polymer, Quaternion.Euler(-8f, 0f, 0f));
            AddSkinPart(root.transform, skinBody, "Stock", new Vector3(0f, -0.015f, -0.30f),
                new Vector3(0.15f, 0.12f, 0.24f), polymer);
            AddSkinPart(root.transform, skinBody, "Pistol Grip", new Vector3(0.015f, -0.19f, -0.105f),
                new Vector3(0.09f, 0.20f, 0.11f), receiver, Quaternion.Euler(-14f, 0f, 0f));

            Part(root.transform, "Barrel", PrimitiveType.Cylinder, new Vector3(0f, 0.005f, 0.59f),
                new Vector3(0.035f, 0.19f, 0.035f), steel, Quaternion.Euler(90f, 0f, 0f));
            Part(root.transform, "Muzzle Brake", PrimitiveType.Cylinder, new Vector3(0f, 0.005f, 0.78f),
                new Vector3(0.055f, 0.045f, 0.055f), receiver, Quaternion.Euler(90f, 0f, 0f));
            Part(root.transform, "Stock Rubber Pad", PrimitiveType.Cube, new Vector3(0f, -0.015f, -0.43f),
                new Vector3(0.16f, 0.13f, 0.045f), rubber);
            Part(root.transform, "Top Picatinny Rail", PrimitiveType.Cube, new Vector3(0f, 0.09f, 0.12f),
                new Vector3(0.10f, 0.025f, 0.53f), steel);
            Part(root.transform, "Optic Body", PrimitiveType.Cube, new Vector3(0f, 0.19f, 0.03f),
                new Vector3(0.12f, 0.12f, 0.18f), receiver);
            Part(root.transform, "Optic Lens", PrimitiveType.Cylinder, new Vector3(0f, 0.19f, 0.125f),
                new Vector3(0.08f, 0.018f, 0.08f), glass, Quaternion.Euler(90f, 0f, 0f));
            Part(root.transform, "Front Sight", PrimitiveType.Cube, new Vector3(0f, 0.16f, 0.55f),
                new Vector3(0.035f, 0.09f, 0.045f), steel);
            Part(root.transform, "Charging Handle", PrimitiveType.Cube, new Vector3(0.105f, 0.065f, -0.03f),
                new Vector3(0.045f, 0.035f, 0.12f), steel);
            Part(root.transform, "Fire Selector", PrimitiveType.Cube, new Vector3(0.103f, -0.045f, 0.02f),
                new Vector3(0.018f, 0.045f, 0.08f), red);
            Part(root.transform, "Trigger Guard", PrimitiveType.Cube, new Vector3(0f, -0.13f, -0.09f),
                new Vector3(0.09f, 0.018f, 0.12f), steel);
            Part(root.transform, "Trigger", PrimitiveType.Cube, new Vector3(0f, -0.15f, -0.08f),
                new Vector3(0.018f, 0.055f, 0.025f), steel);

            for (int i = 0; i < 7; i++)
            {
                float z = 0.18f + i * 0.037f;
                Part(root.transform, "Handguard Vent " + i, PrimitiveType.Cube,
                    new Vector3(0.087f, 0.018f, z), new Vector3(0.008f, 0.055f, 0.018f), rubber);
                Part(root.transform, "Handguard Vent L " + i, PrimitiveType.Cube,
                    new Vector3(-0.087f, 0.018f, z), new Vector3(0.008f, 0.055f, 0.018f), rubber);
            }
            for (int i = 0; i < 4; i++)
            {
                float y = -0.12f - i * 0.045f;
                Part(root.transform, "Magazine Rib " + i, PrimitiveType.Cube,
                    new Vector3(0f, y, 0.09f), new Vector3(0.082f, 0.012f, 0.008f), receiver);
            }

            Renderer panelA = Part(root.transform, "Skin Accent Panel A", PrimitiveType.Cube,
                new Vector3(0.097f, 0.018f, 0.04f), new Vector3(0.012f, 0.065f, 0.16f), red);
            Renderer panelB = Part(root.transform, "Skin Accent Panel B", PrimitiveType.Cube,
                new Vector3(-0.097f, 0.018f, 0.04f), new Vector3(0.012f, 0.065f, 0.16f), red);
            skinAccents.Add(panelA);
            skinAccents.Add(panelB);

            Part(root.transform, "Left Forearm Sleeve", PrimitiveType.Capsule, new Vector3(-0.25f, -0.37f, 0.08f),
                new Vector3(0.12f, 0.31f, 0.13f), sleeve, Quaternion.Euler(0f, 0f, -38f));
            Part(root.transform, "Right Forearm Sleeve", PrimitiveType.Capsule, new Vector3(0.24f, -0.36f, -0.10f),
                new Vector3(0.12f, 0.30f, 0.13f), sleeve, Quaternion.Euler(0f, 0f, 38f));
            Part(root.transform, "Left Glove", PrimitiveType.Sphere, new Vector3(-0.13f, -0.19f, 0.30f),
                new Vector3(0.12f, 0.09f, 0.16f), glove);
            Part(root.transform, "Right Glove", PrimitiveType.Sphere, new Vector3(0.11f, -0.15f, -0.03f),
                new Vector3(0.11f, 0.09f, 0.13f), glove);
            Part(root.transform, "Glove Stitch Left", PrimitiveType.Cube, new Vector3(-0.13f, -0.145f, 0.30f),
                new Vector3(0.085f, 0.008f, 0.11f), stitching);
            Part(root.transform, "Glove Stitch Right", PrimitiveType.Cube, new Vector3(0.11f, -0.105f, -0.03f),
                new Vector3(0.075f, 0.008f, 0.09f), stitching);

            WeaponHitscan weapon = root.AddComponent<WeaponHitscan>();
            weapon.Configure(aimCamera);
            root.AddComponent<PrototypeWeaponMotion>();
            WeaponSkinApplicator skin = root.AddComponent<WeaponSkinApplicator>();
            SerializedObject serializedSkin = new SerializedObject(skin);
            serializedSkin.FindProperty("weaponId").stringValue = "ak47";
            SetRenderers(serializedSkin.FindProperty("skinRenderers"), skinBody.ToArray());
            SetRenderers(serializedSkin.FindProperty("skinAccentRenderers"), skinAccents.ToArray());
            serializedSkin.ApplyModifiedPropertiesWithoutUndo();
            return root;
        }

        private static void SetRenderers(SerializedProperty property, Renderer[] renderers)
        {
            property.arraySize = renderers.Length;
            for (int i = 0; i < renderers.Length; i++)
                property.GetArrayElementAtIndex(i).objectReferenceValue = renderers[i];
        }

        private static Renderer AddSkinPart(Transform parent, List<Renderer> list, string name,
            Vector3 position, Vector3 scale, Material material, Quaternion? rotation = null)
        {
            Renderer renderer = Part(parent, name, PrimitiveType.Cube, position, scale, material, rotation);
            list.Add(renderer);
            return renderer;
        }

        private static Renderer Part(Transform parent, string name, PrimitiveType type,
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
            return renderer;
        }

        private static Material Make(string name, Color color, float metallic, float smoothness)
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
            if (material.HasProperty("_Smoothness")) material.SetFloat("_Smoothness", smoothness);
            EditorUtility.SetDirty(material);
            return material;
        }
    }
}
#endif