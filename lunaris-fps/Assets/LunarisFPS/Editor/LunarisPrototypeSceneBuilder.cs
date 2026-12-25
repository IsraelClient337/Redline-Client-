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

            LunarisVisualEnvironmentBuilder.Build();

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

            GameObject weaponRoot = LunarisWeaponViewModelBuilder.Build(cameraObject.transform, cameraObject.GetComponent<Camera>());

            CreateMobileHud(input);
            CreateCosmeticsShop(weaponRoot, bootstrap.GetComponent<LunarisProfile>());
            bootstrap.AddComponent<LunarisSceneWiring>();

            for (int i = 0; i < 5; i++)
            {
                GameObject target = new GameObject("Training Bot " + (i + 1));
                target.transform.position = new Vector3((i - 2) * 3.2f, 0f, 4f + (i % 2) * 3f);
                CharacterController botController = target.AddComponent<CharacterController>();
                botController.height = 1.8f;
                botController.radius = 0.34f;
                botController.center = new Vector3(0f, 0.9f, 0f);
                LunarisBotVisualBuilder.Build(target.transform, i % 2 == 0);
                target.AddComponent<TargetHealth>();
                SimpleBotBrain bot = target.AddComponent<SimpleBotBrain>();
                bot.SetTarget(cameraObject.transform);
            }

            string folder = "Assets/LunarisFPS/Scenes";
            if (!AssetDatabase.IsValidFolder(folder))
            {
                if (!AssetDatabase.IsValidFolder("Assets/LunarisFPS"))
                    AssetDatabase.CreateFolder("Assets", "LunarisFPS");
                AssetDatabase.CreateFolder("Assets/LunarisFPS", "Scenes");
            }
            string scenePath = folder + "/Lunaris_Training.unity";
            EditorSceneManager.SaveScene(scene, scenePath);
            EditorBuildSettings.scenes = new[] { new EditorBuildSettingsScene(scenePath, true) };
            AssetDatabase.SaveAssets();
            Debug.Log("Lunaris starter training scene created with greybox rifle, touch zones and mobile HUD. Replace prototype geometry and test input on device.");
        }

        private static void CreateCosmeticsShop(GameObject weaponRoot, LunarisProfile profile)
        {
            GameObject canvasObject = new GameObject("Lunaris Cosmetics Canvas",
                typeof(RectTransform), typeof(Canvas), typeof(CanvasScaler), typeof(GraphicRaycaster));
            Canvas canvas = canvasObject.GetComponent<Canvas>();
            canvas.renderMode = RenderMode.ScreenSpaceOverlay;
            canvas.sortingOrder = 12;
            CanvasScaler scaler = canvasObject.GetComponent<CanvasScaler>();
            scaler.uiScaleMode = CanvasScaler.ScaleMode.ScaleWithScreenSize;
            scaler.referenceResolution = new Vector2(1920f, 1080f);
            scaler.matchWidthOrHeight = 0.5f;

            GameObject panel = new GameObject("Cosmetics Panel",
                typeof(RectTransform), typeof(CanvasRenderer), typeof(Image));
            panel.transform.SetParent(canvasObject.transform, false);
            RectTransform panelRect = panel.GetComponent<RectTransform>();
            panelRect.anchorMin = panelRect.anchorMax = new Vector2(0.5f, 0.5f);
            panelRect.sizeDelta = new Vector2(650f, 790f);
            panel.GetComponent<Image>().color = new Color(0.035f, 0.055f, 0.075f, 0.97f);

            CreateShopText("SKIN COLLECTION", panel.transform, new Vector2(24f, -18f),
                new Vector2(-100f, -92f), 34, TextAnchor.MiddleLeft);
            Text gold = CreateShopText("1200 G", panel.transform, new Vector2(-190f, -18f),
                new Vector2(-92f, -92f), 25, TextAnchor.MiddleRight);
            Text status = CreateShopText("Choose a finish to unlock and equip it.",
                panel.transform, new Vector2(22f, 8f), new Vector2(-22f, 66f), 19, TextAnchor.MiddleLeft);

            GameObject scrollObject = new GameObject("Skin Scroll View",
                typeof(RectTransform), typeof(Image), typeof(Mask), typeof(ScrollRect));
            scrollObject.transform.SetParent(panel.transform, false);
            RectTransform scrollRectTransform = scrollObject.GetComponent<RectTransform>();
            scrollRectTransform.anchorMin = new Vector2(0f, 0f);
            scrollRectTransform.anchorMax = new Vector2(1f, 1f);
            scrollRectTransform.offsetMin = new Vector2(22f, 92f);
            scrollRectTransform.offsetMax = new Vector2(-22f, -112f);
            scrollObject.GetComponent<Image>().color = new Color(0f, 0f, 0f, 0.22f);
            scrollObject.GetComponent<Mask>().showMaskGraphic = false;

            GameObject contentObject = new GameObject("Skin List",
                typeof(RectTransform), typeof(VerticalLayoutGroup), typeof(ContentSizeFitter));
            contentObject.transform.SetParent(scrollObject.transform, false);
            RectTransform contentRect = contentObject.GetComponent<RectTransform>();
            contentRect.anchorMin = new Vector2(0f, 1f);
            contentRect.anchorMax = new Vector2(1f, 1f);
            contentRect.pivot = new Vector2(0.5f, 1f);
            contentRect.sizeDelta = Vector2.zero;
            VerticalLayoutGroup layout = contentObject.GetComponent<VerticalLayoutGroup>();
            layout.spacing = 8f;
            layout.padding = new RectOffset(8, 8, 8, 8);
            layout.childControlWidth = true;
            layout.childControlHeight = false;
            layout.childForceExpandWidth = true;
            layout.childForceExpandHeight = false;
            ContentSizeFitter fitter = contentObject.GetComponent<ContentSizeFitter>();
            fitter.horizontalFit = ContentSizeFitter.FitMode.Unconstrained;
            fitter.verticalFit = ContentSizeFitter.FitMode.PreferredSize;

            ScrollRect scroll = scrollObject.GetComponent<ScrollRect>();
            scroll.viewport = scrollRectTransform;
            scroll.content = contentRect;
            scroll.horizontal = false;
            scroll.vertical = true;
            scroll.movementType = ScrollRect.MovementType.Clamped;

            GameObject shopObject = new GameObject("Cosmetics Shop Logic");
            shopObject.transform.SetParent(panel.transform, false);
            CosmeticsShopUI shop = shopObject.AddComponent<CosmeticsShopUI>();
            SerializedObject serialized = new SerializedObject(shop);
            serialized.FindProperty("profile").objectReferenceValue = profile;
            serialized.FindProperty("selectedWeapon").objectReferenceValue =
                weaponRoot.GetComponent<WeaponSkinApplicator>();
            serialized.FindProperty("selectedWeaponId").stringValue = "ak47";
            serialized.FindProperty("listRoot").objectReferenceValue = contentRect;
            serialized.FindProperty("itemButtonPrefab").objectReferenceValue = null;
            serialized.FindProperty("goldLabel").objectReferenceValue = gold;
            serialized.FindProperty("statusLabel").objectReferenceValue = status;
            serialized.ApplyModifiedPropertiesWithoutUndo();

            Button close = CreateShopButton("CLOSE", panel.transform,
                new Vector2(-105f, -18f), new Vector2(-22f, -92f), new Vector2(82f, 56f));
            close.onClick.AddListener(() => panel.SetActive(false));

            Button open = CreateShopButton("SKINS", canvasObject.transform,
                new Vector2(22f, -18f), new Vector2(210f, -82f), new Vector2(170f, 58f));
            open.onClick.AddListener(() => panel.SetActive(!panel.activeSelf));
            panel.SetActive(false);
        }

        private static Button CreateShopButton(string label, Transform parent,
            Vector2 offsetMin, Vector2 offsetMax, Vector2 size)
        {
            GameObject buttonObject = new GameObject(label + " Button",
                typeof(RectTransform), typeof(CanvasRenderer), typeof(Image), typeof(Button));
            buttonObject.transform.SetParent(parent, false);
            RectTransform rect = buttonObject.GetComponent<RectTransform>();
            rect.anchorMin = new Vector2(0f, 1f);
            rect.anchorMax = new Vector2(0f, 1f);
            rect.pivot = new Vector2(0f, 1f);
            rect.anchoredPosition = new Vector2(offsetMin.x, offsetMin.y);
            rect.sizeDelta = size;
            Image image = buttonObject.GetComponent<Image>();
            image.color = new Color(0.12f, 0.25f, 0.34f, 0.98f);
            Button button = buttonObject.GetComponent<Button>();
            button.targetGraphic = image;
            CreateShopText(label, buttonObject.transform, Vector2.zero, Vector2.zero, 22,
                TextAnchor.MiddleCenter, true);
            return button;
        }

        private static Text CreateShopText(string value, Transform parent,
            Vector2 offsetMin, Vector2 offsetMax, int fontSize, TextAnchor alignment, bool stretch = false)
        {
            GameObject textObject = new GameObject(value + " Text",
                typeof(RectTransform), typeof(CanvasRenderer), typeof(Text));
            textObject.transform.SetParent(parent, false);
            RectTransform rect = textObject.GetComponent<RectTransform>();
            if (stretch)
            {
                rect.anchorMin = Vector2.zero;
                rect.anchorMax = Vector2.one;
                rect.offsetMin = new Vector2(4f, 2f);
                rect.offsetMax = new Vector2(-4f, -2f);
            }
            else
            {
                rect.anchorMin = Vector2.zero;
                rect.anchorMax = Vector2.one;
                rect.offsetMin = offsetMin;
                rect.offsetMax = offsetMax;
            }
            Text text = textObject.GetComponent<Text>();
            text.text = value;
            text.font = Resources.GetBuiltinResource<Font>("Arial.ttf");
            text.fontSize = fontSize;
            text.color = Color.white;
            text.alignment = alignment;
            text.raycastTarget = false;
            return text;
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