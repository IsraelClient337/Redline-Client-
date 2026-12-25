using UnityEngine;
using UnityEngine.EventSystems;

namespace LunarisFPS
{
    public sealed class MobileMoveTouchArea : MonoBehaviour, IPointerDownHandler, IDragHandler, IPointerUpHandler
    {
        [SerializeField] private MobileFPSInput input;
        public void Configure(MobileFPSInput value) => input = value;\n        public void OnPointerDown(PointerEventData eventData) => input?.BeginMove(eventData);
        public void OnDrag(PointerEventData eventData) => input?.DragMove(eventData);
        public void OnPointerUp(PointerEventData eventData) => input?.EndMove(eventData);
    }
}
