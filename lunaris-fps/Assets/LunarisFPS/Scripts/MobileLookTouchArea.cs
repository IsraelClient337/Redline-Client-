using UnityEngine;
using UnityEngine.EventSystems;

namespace LunarisFPS
{
    public sealed class MobileLookTouchArea : MonoBehaviour, IPointerDownHandler, IDragHandler, IPointerUpHandler
    {
        [SerializeField] private MobileFPSInput input;
        public void Configure(MobileFPSInput value) => input = value;\n        public void OnPointerDown(PointerEventData eventData) => input?.BeginLook(eventData);
        public void OnDrag(PointerEventData eventData) => input?.DragLook(eventData);
        public void OnPointerUp(PointerEventData eventData) => input?.EndLook(eventData);
    }
}
