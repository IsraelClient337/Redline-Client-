#if UNITY_EDITOR
using UnityEditor;
using UnityEditor.SceneManagement;
using UnityEngine;
using UnityEngine.SceneManagement;
using UnityEngine.UI;
using UnityEngine.EventSystems;

namespace LunarisFPS.Editor
{
    public static class LunarisPrototypeSceneBuilder
    {
        [MenuItem("Lunaris/Build Starter FPS Scene")]
        public static void Build()
        {
            Scene scene = EditorSceneManager.NewScene(NewSceneSetup.EmptyScene, NewSceneMode.Single);
            GameObject bootstrap = new GameObject("Lunaris Bootstrap");
            bootstrap.AddComponent<LunarisMobileBootstrap>();
            bootstrap.AddComponent<LunarisProfile>();
            bootstrap.AddComponent<MatchProgression>();
            bootstrap.AddComponent<MatchSessionController>();

            GameObject floor = GameObject.CreatePrimitive(PrimitiveType.Cube);
            floor.name = "Training Ground";
            floor.transform.position = new Vector3(0f, -0.5f, 0f);
            floor.transform.localScale = new Vector3(40f, 1f, 40f);

            GameObject player = new GameObject("Player");
            player.transform.position = new Vector3(0f, 1f, -8f);
            CharacterController cc = player.AddComponent<CharacterController>();
            cc.height = 1.8f;
            cc.radius = 0.35f;
            cc.center = new Vector3(0f, 0.9f, 0f);
            GameObject pivot = new GameObject("Camera Pivot");
            pivot.transform.SetParent(player.transform, false);
            pivot.transform.localPosition = new Vector3(0f, 1.55f, 0f);
            GameObject cameraObject = new GameObject("Player Camera");
            cameraObject.tag = "MainCamera";
            cameraObject.transform.SetParent(pivot.transform, false);
            cameraObject.AddComponent<Camera>();
            cameraObject.AddComponent<AudioListener>();
            MobileFPSInput input = player.AddComponent<MobileFPSInput>();
            LunarisPlayerController movement = player.AddComponent<LunarisPlayerController>();
            movement.ConfigureInput(input, pivot);
            player.AddComponent<LunarisPlayerHealth>();

            GameObject gun = GameObject.CreatePrimitive(PrimitiveType.Cube);
            gun.name = "Prototype Rifle";
            gun.transform.SetParent(cameraObject.transform, false);
            gun.transform.localPosition = new Vector3(0.28f, -0.22f, 0.52f);
            gun.transform.localRotation = Quaternion.identity;
            gun.transform.localScale = new Vector3(0.16f, 0.13f, 0.58f);
            Object.DestroyImmediate(gun.GetComponent<BoxCollider>());
            WeaponHitscan weapon = gun.AddComponent<WeaponHitscan>();
            weapon.Configure(cameraObject.GetComponent<Camera>());
            gun.AddComponent<PrototypeWeaponMotion>();

            CreateMobileHud(input);
            bootstrap.AddComponent<LunarisSceneWiring>();

            for (int i = 0; i < 5; i++)
            {
                GameObject target = GameObject.CreatePrimitive(PrimitiveType.Capsule);
                target.name = "Training Bot " + (i + 1);
                target.transform.position = new Vector3((i - 2) * 3.2f, 1f, 4f + (i % 2) * 3f);
                Object.DestroyImmediate(target.GetComponent<CapsuleCollider>());
                target.AddComponent<CharacterController>();
                target.AddComponent<TargetHealth>();
                SimpleBotBrain bot = target.AddComponent<SimpleBotBrain>();
                bot.SetTarget(cameraObject.transform);
            }

            GameObject light = new GameObject("Training Area Light");
            Light areaLight = light.AddComponent<Light>();
            areaLight.type = LightType.Directional;
            areaLight.intensity = 1.15f;
            light.transform.rotation = Quaternion.Euler(50f, -30f, 0f);

            string folder = "Assets/LunarisFPS/Scenes";
            if (!AssetDatabase.IsValidFolder(folder))
            {
                if (!AssetDatabase.IsValidFolder("Assets/LunarisFPS"))
                    AssetDatabase.CreateFolder("Assets", "LunarisFPS");
                AssetDatabase.CreateFolder("Assets/LunarisFPS", "Scenes");
            }
            EditorSceneManager.SaveScene(scene, folder + "/Lunaris_Training.unity");
            AssetDatabase.SaveAssets();
            Debug.Log("Lunaris starter training scene created with greybox rifle, touch zones and mobile HUD. Replace prototype geometry and test input on device.");
        }

        private static void CreateMobileHud(MobileFPSInput input)
        {
            GameObject eventSystem = new GameObject("EventSystem");
            eventSystem.AddComponent<EventSystem>();
            eventSystem.AddComponent<StandaloneInputModule>();

            GameObject canvasObject = new GameObject("Mobile HUD", typeof(RectTransform), typeof(Canvas),
                typeof(CanvasScaler), typeof(GraphicRaycaster));
            Canvas canvas = canvasObject.GetComponent<Canvas>();
            canvas.renderMode = RenderMode.ScreenSpaceOverlay;
            CanvasScaler scaler = canvasObject.GetComponent<CanvasScaler>();
            scaler.uiScaleMode = CanvasScaler.ScaleMode.ScaleWithScreenSize;
            scaler.referenceResolution = new Vector2(1920, 1080);
            scaler.matchWidthOrHeight = 0.5f;

            GameObject moveArea = CreatePanel("Move Touch Area", canvasObject.transform,
                new Vector2(0f, 0f), new Vector2(0.44f, 1f), new Color(1f, 1f, 1f, 0.015f));
            moveArea.AddComponent<MobileMoveTouchArea>().Configure(input);

            GameObject lookArea = CreatePanel("Look Touch Area", canvasObject.transform,
                new Vector2(0.44f, 0f), new Vector2(1f, 1f), new Color(1f, 1f, 1f, 0.005f));
            lookArea.AddComponent<MobileLookTouchArea>().Configure(input);

            CreateLabel("Crosshair", canvasObject.transform, "+", new Vector2(0.5f, 0.5f),
                new Vector2(0.5f, 0.5f), new Vector2(48, 48), 38, Color.white);
            CreateLabel("Health Readout", canvasObject.transform, "HP 100", new Vector2(0.03f, 0.91f),
                new Vector2(0.03f, 0.91f), new Vector2(220, 64), 34, Color.white);
            CreateLabel("Ammo Readout", canvasObject.transform, "30 / 90", new Vector2(0.84f, 0.91f),
                new Vector2(0.84f, 0.91f), new Vector2(220, 64), 34, Color.white);

            CreateHudButton(canvasObject.transform, "FIRE", MobileHudAction.Fire,
                new Vector2(0.86f, 0.17f), new Vector2(150, 150), new Color(0.75f, 0.12f, 0.12f, 0.72f));
            CreateHudButton(canvasObject.transform, "AIM", MobileHudAction.Aim,
                new Vector2(0.70f, 0.20f), new Vector2(118, 118), new Color(0.12f, 0.28f, 0.48f, 0.72f));
            CreateHudButton(canvasObject.transform, "JUMP", MobileHudAction.Jump,
                new Vector2(0.93f, 0.39f), new Vector2(104, 104), new Color(0.15f, 0.38f, 0.2f, 0.72f));
            CreateHudButton(canvasObject.transform, "CROUCH", MobileHudAction.Crouch,
                new Vector2(0.79f, 0.07f), new Vector2(112, 92), new Color(0.18f, 0.2f, 0.25f, 0.72f));
            CreateHudButton(canvasObject.transform, "RELOAD", MobileHudAction.Reload,
                new Vector2(0.93f, 0.61f), new Vector2(112, 92), new Color(0.18f, 0.2f, 0.25f, 0.72f));
            CreateHudButton(canvasObject.transform, "INSPECT", MobileHudAction.Inspect,
                new Vector2(0.77f, 0.62f), new Vector2(112, 92), new Color(0.18f, 0.2f, 0.25f, 0.72f));

            canvasObject.AddComponent<LunarisHudReadout>();
        }

        private static GameObject CreatePanel(string name, Transform parent, Vector2 min, Vector2 max, Color color)
        {
            GameObject go = new GameObject(name, typeof(RectTransform), typeof(CanvasRenderer), typeof(Image));
            go.transform.SetParent(parent, false);
            RectTransform rect = go.GetComponent<RectTransform>();
            rect.anchorMin = min;
            rect.anchorMax = max;
            rect.offsetMin = Vector2.zero;
            rect.offsetMax = Vector2.zero;
            Image image = go.GetComponent<Image>();
            image.color = color;
            image.raycastTarget = true;
            return go;
        }

        private static void CreateHudButton(Transform parent, string label, MobileHudAction action,
            Vector2 anchor, Vector2 size, Color color)
        {
            GameObject go = CreatePanel(label + " Button", parent, anchor, anchor, color);
            RectTransform rect = go.GetComponent<RectTransform>();
            rect.sizeDelta = size;
            rect.anchoredPosition = Vector2.zero;
            go.AddComponent<MobileHudButton>().Configure(action);
            CreateLabel(label + " Text", go.transform, label, Vector2.zero, Vector2.one,
                size, 22, Color.white);
        }

        private static void CreateLabel(string name, Transform parent, string value, Vector2 min,
            Vector2 max, Vector2 size, int fontSize, Color color)
        {
            GameObject go = new GameObject(name, typeof(RectTransform), typeof(CanvasRenderer), typeof(Text));
            go.transform.SetParent(parent, false);
            RectTransform rect = go.GetComponent<RectTransform>();
            rect.anchorMin = min;
            rect.anchorMax = max;
            rect.sizeDelta = size;
            rect.anchoredPosition = Vector2.zero;
            Text text = go.GetComponent<Text>();
            text.text = value;
            text.font = Resources.GetBuiltinResource<Font>("Arial.ttf");
            text.fontSize = fontSize;
            text.color = color;
            text.alignment = TextAnchor.MiddleCenter;
            text.raycastTarget = false;
        }
    }
}
#endif