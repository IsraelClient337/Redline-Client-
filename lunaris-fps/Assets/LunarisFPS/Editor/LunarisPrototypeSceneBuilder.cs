#if UNITY_EDITOR
using UnityEditor;
using UnityEditor.SceneManagement;
using UnityEngine;
using UnityEngine.SceneManagement;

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

            for (int i = 0; i < 5; i++)
            {
                GameObject target = GameObject.CreatePrimitive(PrimitiveType.Capsule);
                target.name = "Training Bot " + (i + 1);
                target.transform.position = new Vector3((i - 2) * 3.2f, 1f, 4f + (i % 2) * 3f);
                Object.DestroyImmediate(target.GetComponent<CapsuleCollider>());\n                target.AddComponent<CharacterController>();\n                target.AddComponent<TargetHealth>();\n                SimpleBotBrain bot = target.AddComponent<SimpleBotBrain>();\n                bot.SetTarget(cameraObject.transform);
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
            Debug.Log("Lunaris starter training scene created. Add mobile Canvas controls and wire their events before Android testing.");
        }
    }
}
#endif