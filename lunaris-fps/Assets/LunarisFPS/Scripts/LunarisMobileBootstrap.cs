using UnityEngine;

namespace LunarisFPS
{
    [DefaultExecutionOrder(-1000)]
    public sealed class LunarisMobileBootstrap : MonoBehaviour
    {
        [SerializeField, Range(30, 120)] private int targetFrameRate = 90;
        [SerializeField] private bool keepScreenAwake = true;

        private void Awake()
        {
            Screen.orientation = ScreenOrientation.LandscapeLeft;
            Screen.autorotateToPortrait = false;
            Screen.autorotateToPortraitUpsideDown = false;
            Screen.autorotateToLandscapeLeft = true;
            Screen.autorotateToLandscapeRight = true;

            Application.targetFrameRate = targetFrameRate;
            QualitySettings.vSyncCount = 0;

            if (keepScreenAwake)
                Screen.sleepTimeout = SleepTimeout.NeverSleep;
        }
    }
}
