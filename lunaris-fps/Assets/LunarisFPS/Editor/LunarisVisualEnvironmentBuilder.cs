#if UNITY_EDITOR
using UnityEditor;
using UnityEngine;
using UnityEngine.Rendering;

namespace LunarisFPS.Editor
{
    public static class LunarisVisualEnvironmentBuilder
    {
        private static Material asphalt;
        private static Material concrete;
        private static Material concreteDark;
        private static Material metal;
        private static Material rust;
        private static Material crate;
        private static Material crateLight;
        private static Material accent;
        private static Material glass;
        private static Material line;
        private static Material hazard;

        public static void Build()
        {
            asphalt = MakeMaterial("Lunaris Asphalt", new Color(0.105f, 0.12f, 0.13f), 0.08f, 0.18f);
            concrete = MakeMaterial("Lunaris Concrete", new Color(0.39f, 0.40f, 0.38f), 0.02f, 0.12f);
            concreteDark = MakeMaterial("Lunaris Dark Concrete", new Color(0.20f, 0.22f, 0.22f), 0.03f, 0.12f);
            metal = MakeMaterial("Lunaris Painted Steel", new Color(0.16f, 0.22f, 0.25f), 0.58f, 0.42f);
            rust = MakeMaterial("Lunaris Rust", new Color(0.36f, 0.17f, 0.09f), 0.42f, 0.28f);
            crate = MakeMaterial("Lunaris Crate Olive", new Color(0.27f, 0.30f, 0.22f), 0.05f, 0.18f);
            crateLight = MakeMaterial("Lunaris Crate Sand", new Color(0.48f, 0.40f, 0.27f), 0.03f, 0.16f);
            accent = MakeMaterial("Lunaris Safety Red", new Color(0.62f, 0.10f, 0.075f), 0.18f, 0.30f);
            glass = MakeMaterial("Lunaris Dark Glass", new Color(0.045f, 0.09f, 0.12f), 0.72f, 0.72f);
            line = MakeMaterial("Lunaris Road Marking", new Color(0.72f, 0.66f, 0.49f), 0.0f, 0.2f, 0.8f);
            hazard = MakeMaterial("Lunaris Hazard Paint", new Color(0.86f, 0.58f, 0.08f), 0.05f, 0.28f, 1.5f);

            CreateBox("Asphalt Yard", new Vector3(0f, -0.55f, 0f), new Vector3(64f, 1f, 64f), asphalt);
            BuildPerimeter();
            BuildWarehouse();
            BuildContainers();
            BuildCoverAndProps();
            BuildGroundDetails();
            BuildLighting();
            AssetDatabase.SaveAssets();
            AssetDatabase.Refresh();
        }

        private static void BuildPerimeter()
        {
            CreateBox("North Boundary", new Vector3(0f, 3f, 31f), new Vector3(64f, 7f, 1.5f), concreteDark);
            CreateBox("South Boundary", new Vector3(0f, 3f, -31f), new Vector3(64f, 7f, 1.5f), concreteDark);
            CreateBox("East Boundary", new Vector3(31f, 3f, 0f), new Vector3(1.5f, 7f, 64f), concreteDark);
            CreateBox("West Boundary", new Vector3(-31f, 3f, 0f), new Vector3(1.5f, 7f, 64f), concreteDark);
            for (int i = -3; i <= 3; i++)
            {
                CreateBox("Wall Buttress", new Vector3(i * 8f, 3.1f, 30.1f), new Vector3(0.55f, 7.2f, 0.8f), concrete);
                CreateBox("Wall Buttress", new Vector3(i * 8f, 3.1f, -30.1f), new Vector3(0.55f, 7.2f, 0.8f), concrete);
            }
        }

        private static void BuildWarehouse()
        {
            Vector3 center = new Vector3(-17f, 0f, 18f);
            CreateBox("Warehouse Main", center + new Vector3(0f, 4f, 0f), new Vector3(17f, 8f, 12f), concreteDark);
            CreateBox("Warehouse Roof", center + new Vector3(0f, 8.2f, 0f), new Vector3(18f, 0.5f, 13f), metal);
            CreateBox("Warehouse Front Loading Bay", center + new Vector3(0f, 2.1f, -6.08f), new Vector3(6f, 4.2f, 0.18f), metal);
            CreateBox("Loading Bay Shadow", center + new Vector3(0f, 2.0f, -6.2f), new Vector3(4.8f, 3.5f, 0.12f), glass);
            for (int x = -1; x <= 1; x++)
            {
                CreateBox("Warehouse Window", center + new Vector3(x * 4.8f, 5.2f, -6.12f),
                    new Vector3(2.2f, 1.1f, 0.16f), glass);
                CreateBox("Window Frame", center + new Vector3(x * 4.8f, 5.85f, -6.2f),
                    new Vector3(2.5f, 0.12f, 0.18f), metal);
            }
            CreateBox("Warehouse Red Beam", center + new Vector3(0f, 0.55f, -6.35f),
                new Vector3(17f, 0.22f, 0.22f), accent);
            for (int i = 0; i < 7; i++)
            {
                CreateBox("Roof Rib", center + new Vector3(-7.2f + i * 2.4f, 8.48f, 0f),
                    new Vector3(0.12f, 0.22f, 12.6f), concrete);
            }
        }

        private static void BuildContainers()
        {
            CreateContainer("Blue Shipping Container", new Vector3(17f, 1.5f, 14f), metal, accent);
            CreateContainer("Rust Shipping Container", new Vector3(17f, 1.5f, 1f), rust, concrete);
            CreateBox("Container Stack", new Vector3(23f, 4.5f, 13f), new Vector3(8f, 3f, 8f), crateLight);
            CreateBox("Container Stack Top", new Vector3(23f, 6.1f, 13f), new Vector3(8.2f, 0.18f, 8.2f), metal);
        }

        private static void CreateContainer(string name, Vector3 position, Material body, Material trim)
        {
            CreateBox(name, position, new Vector3(10f, 3f, 7f), body);
            for (int i = -4; i <= 4; i++)
                CreateBox(name + " Rib", position + new Vector3(i * 1.08f, 0f, -3.58f),
                    new Vector3(0.12f, 2.85f, 0.16f), trim);
            CreateBox(name + " Top Edge", position + new Vector3(0f, 1.53f, -3.58f),
                new Vector3(10.1f, 0.12f, 0.18f), trim);
            CreateBox(name + " Bottom Edge", position + new Vector3(0f, -1.53f, -3.58f),
                new Vector3(10.1f, 0.12f, 0.18f), trim);
        }

        private static void BuildCoverAndProps()
        {
            for (int i = 0; i < 4; i++)
            {
                float x = i < 2 ? -13f + i * 3f : 10f + (i - 2) * 3f;
                CreateBox("Tactical Concrete Cover", new Vector3(x, 0.72f, 5f + (i % 2) * 6f),
                    new Vector3(2.5f, 1.45f, 1.1f), concrete);
                CreateBox("Cover Top Edge", new Vector3(x, 1.48f, 5f + (i % 2) * 6f),
                    new Vector3(2.58f, 0.12f, 1.16f), concreteDark);
            }

            for (int i = 0; i < 6; i++)
            {
                Vector3 p = new Vector3(-22f + (i % 3) * 4.2f, 0.8f, -9f + (i / 3) * 3.2f);
                CreateBox("Supply Crate", p, new Vector3(2.2f, 1.6f, 2.2f), i % 2 == 0 ? crate : crateLight);
                CreateBox("Crate Strap", p + new Vector3(0f, 0f, -1.12f),
                    new Vector3(2.25f, 0.12f, 0.08f), metal);
            }

            CreateCylinder("Fuel Drum", new Vector3(8f, 0.8f, -8f), new Vector3(0.9f, 1.6f, 0.9f), rust);
            CreateCylinder("Fuel Drum", new Vector3(10f, 0.8f, -8f), new Vector3(0.9f, 1.6f, 0.9f), metal);
            CreateBox("Drum Warning Band", new Vector3(8f, 0.82f, -8f), new Vector3(0.94f, 0.22f, 0.94f), hazard);
            CreateBox("Hazard Floor Stripe A", new Vector3(-6f, -0.018f, -13f), new Vector3(5f, 0.025f, 0.16f), hazard);
            CreateBox("Hazard Floor Stripe B", new Vector3(-6f, -0.018f, -14.1f), new Vector3(5f, 0.025f, 0.16f), hazard);
            CreateBox("Warehouse Loading Bollard 1", new Vector3(-25f, 0.55f, 9f), new Vector3(0.28f, 1.1f, 0.28f), hazard);
            CreateBox("Warehouse Loading Bollard 2", new Vector3(-9f, 0.55f, 9f), new Vector3(0.28f, 1.1f, 0.28f), hazard);
            CreateBox("Concrete Barrier", new Vector3(0f, 0.55f, -18f), new Vector3(12f, 1.1f, 1.1f), concrete);
        }

        private static void BuildGroundDetails()
        {
            for (int i = -4; i <= 4; i++)
            {
                CreateBox("Parking Line", new Vector3(i * 3.5f, -0.035f, -25f),
                    new Vector3(0.12f, 0.025f, 5f), line);
            }
            CreateBox("Center Lane Marking", new Vector3(0f, -0.025f, -1f),
                new Vector3(0.16f, 0.03f, 15f), line);
            CreateBox("Warehouse Loading Mark", new Vector3(-17f, -0.025f, 9f),
                new Vector3(11f, 0.03f, 0.18f), accent);
            for (int i = 0; i < 4; i++)
            {
                CreateBox("Drain Channel", new Vector3(-27f + i * 1.2f, -0.02f, 0f),
                    new Vector3(0.08f, 0.03f, 16f), metal);
            }
        }

        private static void BuildLighting()
        {
            GameObject sun = new GameObject("Lunaris Sun");
            Light light = sun.AddComponent<Light>();
            light.type = LightType.Directional;
            light.intensity = 1.25f;
            light.color = new Color(1f, 0.88f, 0.72f);
            light.shadows = LightShadows.Soft;
            light.shadowStrength = 0.82f;
            sun.transform.rotation = Quaternion.Euler(42f, -32f, 0f);
            RenderSettings.sun = light;
            RenderSettings.ambientMode = AmbientMode.Trilight;
            RenderSettings.ambientSkyColor = new Color(0.42f, 0.50f, 0.62f);
            RenderSettings.ambientEquatorColor = new Color(0.30f, 0.31f, 0.30f);
            RenderSettings.ambientGroundColor = new Color(0.12f, 0.11f, 0.10f);
            RenderSettings.fog = true;
            RenderSettings.fogColor = new Color(0.48f, 0.48f, 0.46f);
            RenderSettings.fogMode = FogMode.ExponentialSquared;
            RenderSettings.fogDensity = 0.0035f;

            Shader skyShader = Shader.Find("Skybox/Procedural");
            if (skyShader != null)
            {
                Material sky = new Material(skyShader);
                sky.SetFloat("_AtmosphereThickness", 1.15f);
                sky.SetFloat("_Exposure", 1.1f);
                sky.SetFloat("_SunSize", 0.035f);
                RenderSettings.skybox = sky;
            }
            QualitySettings.shadowDistance = 65f;
            QualitySettings.antiAliasing = 2;
        }

        private static Material MakeMaterial(string name, Color color, float metallic, float smoothness, float tiling = 2f)
        {
            EnsureGeneratedFolders();
            Shader shader = Shader.Find("Universal Render Pipeline/Lit");
            if (shader == null) shader = Shader.Find("Standard");
            string safe = SafeName(name);
            string materialPath = "Assets/LunarisFPS/Generated/Materials/" + safe + ".mat";
            Material material = AssetDatabase.LoadAssetAtPath<Material>(materialPath);
            if (material == null)
            {
                material = new Material(shader);
                material.name = name;
                AssetDatabase.CreateAsset(material, materialPath);
            }
            material.shader = shader;
            material.color = color;
            if (material.HasProperty("_Metallic")) material.SetFloat("_Metallic", metallic);
            if (material.HasProperty("_Smoothness")) material.SetFloat("_Smoothness", smoothness);

            string texturePath = "Assets/LunarisFPS/Generated/Textures/" + safe + "_Surface.asset";
            Texture2D surface = AssetDatabase.LoadAssetAtPath<Texture2D>(texturePath);
            if (surface == null)
            {
                surface = MakeSurfaceTexture(name, 128, name.GetHashCode());
                AssetDatabase.CreateAsset(surface, texturePath);
            }
            material.mainTexture = surface;
            material.mainTextureScale = new Vector2(tiling, tiling);
            EditorUtility.SetDirty(material);
            return material;
        }

        private static void EnsureGeneratedFolders()
        {
            if (!AssetDatabase.IsValidFolder("Assets/LunarisFPS/Generated"))
                AssetDatabase.CreateFolder("Assets/LunarisFPS", "Generated");
            if (!AssetDatabase.IsValidFolder("Assets/LunarisFPS/Generated/Materials"))
                AssetDatabase.CreateFolder("Assets/LunarisFPS/Generated", "Materials");
            if (!AssetDatabase.IsValidFolder("Assets/LunarisFPS/Generated/Textures"))
                AssetDatabase.CreateFolder("Assets/LunarisFPS/Generated", "Textures");
        }

        private static string SafeName(string value)
        {
            return value.Replace("|", "").Replace(" ", "_").Replace("/", "_").Replace("\\", "_");
        }

        private static Texture2D MakeSurfaceTexture(string label, int size, int seed)
        {
            Texture2D texture = new Texture2D(size, size, TextureFormat.RGB24, true, true);
            texture.name = label + " | procedural surface";
            texture.wrapMode = TextureWrapMode.Repeat;
            texture.filterMode = FilterMode.Bilinear;
            Color[] pixels = new Color[size * size];
            float offsetX = (seed & 1023) * 0.0137f;
            float offsetY = ((seed >> 10) & 1023) * 0.0173f;
            for (int y = 0; y < size; y++)
            {
                for (int x = 0; x < size; x++)
                {
                    float u = x / (float)size;
                    float v = y / (float)size;
                    float broad = Mathf.PerlinNoise(offsetX + u * 5.5f, offsetY + v * 5.5f);
                    float fine = Mathf.PerlinNoise(offsetX + u * 31f, offsetY + v * 31f);
                    float grain = Mathf.PerlinNoise(offsetX + u * 91f, offsetY + v * 91f);
                    float value = Mathf.Clamp(0.78f + broad * 0.15f + fine * 0.09f + grain * 0.055f, 0.72f, 1.08f);
                    pixels[y * size + x] = new Color(value, value, value, 1f);
                }
            }
            texture.SetPixels(pixels);
            texture.Apply(true, true);
            return texture;
        }

        private static GameObject CreateBox(string name, Vector3 position, Vector3 scale, Material material)
        {
            GameObject obj = GameObject.CreatePrimitive(PrimitiveType.Cube);
            obj.name = name;
            obj.transform.position = position;
            obj.transform.localScale = scale;
            obj.GetComponent<Renderer>().sharedMaterial = material;
            obj.isStatic = true;
            return obj;
        }

        private static GameObject CreateCylinder(string name, Vector3 position, Vector3 scale, Material material)
        {
            GameObject obj = GameObject.CreatePrimitive(PrimitiveType.Cylinder);
            obj.name = name;
            obj.transform.position = position;
            obj.transform.localScale = scale;
            obj.GetComponent<Renderer>().sharedMaterial = material;
            obj.isStatic = true;
            return obj;
        }
    }
}
#endif
