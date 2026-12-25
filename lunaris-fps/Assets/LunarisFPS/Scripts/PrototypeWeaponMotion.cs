using System.Collections;
using UnityEngine;

namespace LunarisFPS
{
    public sealed class PrototypeWeaponMotion : MonoBehaviour
    {
        [SerializeField] private float fireKick = 0.055f;
        private Vector3 restPosition;
        private Quaternion restRotation;
        private Coroutine activeMotion;

        private void Awake()
        {
            restPosition = transform.localPosition;
            restRotation = transform.localRotation;
        }

        public void Fire()
        {
            PlayMotion(new Vector3(0f, -fireKick * 0.35f, -fireKick),
                new Vector3(-5f, 0f, 0f), 0.11f);
        }

        public void Reload()
        {
            PlayMotion(new Vector3(0f, -0.16f, -0.08f),
                new Vector3(28f, 0f, -12f), 0.72f);
        }

        public void Inspect()
        {
            PlayMotion(new Vector3(0.04f, -0.12f, -0.03f),
                new Vector3(18f, 22f, 48f), 1.15f);
        }

        public void Switch()
        {
            PlayMotion(new Vector3(0f, -0.3f, -0.2f),
                new Vector3(35f, 0f, 0f), 0.28f);
        }

        private void PlayMotion(Vector3 positionOffset, Vector3 rotationOffset, float duration)
        {
            if (activeMotion != null) StopCoroutine(activeMotion);
            activeMotion = StartCoroutine(MotionRoutine(positionOffset, rotationOffset, duration));
        }

        private IEnumerator MotionRoutine(Vector3 positionOffset, Vector3 rotationOffset, float duration)
        {
            Vector3 startPosition = transform.localPosition;
            Quaternion startRotation = transform.localRotation;
            float half = Mathf.Max(0.04f, duration * 0.5f);
            float elapsed = 0f;
            while (elapsed < half)
            {
                elapsed += Time.deltaTime;
                float t = Mathf.Clamp01(elapsed / half);
                transform.localPosition = Vector3.Lerp(startPosition, restPosition + positionOffset, t);
                transform.localRotation = Quaternion.Slerp(startRotation,
                    restRotation * Quaternion.Euler(rotationOffset), t);
                yield return null;
            }

            elapsed = 0f;
            Vector3 returnPosition = transform.localPosition;
            Quaternion returnRotation = transform.localRotation;
            while (elapsed < half)
            {
                elapsed += Time.deltaTime;
                float t = Mathf.Clamp01(elapsed / half);
                transform.localPosition = Vector3.Lerp(returnPosition, restPosition, t);
                transform.localRotation = Quaternion.Slerp(returnRotation, restRotation, t);
                yield return null;
            }

            transform.localPosition = restPosition;
            transform.localRotation = restRotation;
            activeMotion = null;
        }
    }
}