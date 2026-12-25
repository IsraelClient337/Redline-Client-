using UnityEngine;
using UnityEngine.EventSystems;

namespace LunarisFPS
{
    public enum MobileHudAction { Fire, Aim, Jump, Crouch, Reload, Inspect }

    public sealed class MobileHudButton : MonoBehaviour,
        IPointerDownHandler, IPointerUpHandler, IPointerClickHandler
    {
        [SerializeField] private MobileHudAction action;
        private MobileFPSInput input;

        public void Configure(MobileHudAction value) => action = value;

        private void Awake() => input = FindObjectOfType<MobileFPSInput>();

        public void OnPointerDown(PointerEventData eventData)
        {
            if (input == null) return;
            if (action == MobileHudAction.Fire) input.FireDown();
            if (action == MobileHudAction.Aim) input.AimDown();
        }

        public void OnPointerUp(PointerEventData eventData)
        {
            if (input == null) return;
            if (action == MobileHudAction.Fire) input.FireUp();
            if (action == MobileHudAction.Aim) input.AimUp();
        }

        public void OnPointerClick(PointerEventData eventData)
        {
            if (input == null) return;
            switch (action)
            {
                case MobileHudAction.Jump: input.Jump(); break;
                case MobileHudAction.Crouch: input.Crouch(); break;
                case MobileHudAction.Reload: input.Reload(); break;
                case MobileHudAction.Inspect: input.Inspect(); break;
            }
        }
    }
}