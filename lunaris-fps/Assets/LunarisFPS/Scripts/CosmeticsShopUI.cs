using UnityEngine;
using UnityEngine.UI;

namespace LunarisFPS
{
    public sealed class CosmeticsShopUI : MonoBehaviour
    {
        [SerializeField] private LunarisProfile profile;
        [SerializeField] private WeaponSkinApplicator selectedWeapon;
        [SerializeField] private string selectedWeaponId = "ak47";
        [SerializeField] private Transform listRoot;
        [SerializeField] private Button itemButtonPrefab;
        [SerializeField] private Text goldLabel;
        [SerializeField] private Text statusLabel;

        private void Start()
        {
            if (profile == null) profile = FindObjectOfType<LunarisProfile>();
            BuildList();
            RefreshWallet();
        }

        public void SelectWeapon(string weaponId, WeaponSkinApplicator applicator)
        {
            selectedWeaponId = weaponId;
            selectedWeapon = applicator;
            BuildList();
        }

        private void BuildList()
        {
            if (listRoot == null || itemButtonPrefab == null) return;
            for (int i = listRoot.childCount - 1; i >= 0; i--)
                Destroy(listRoot.GetChild(i).gameObject);

            foreach (CosmeticItem item in CosmeticsCatalog.ForWeapon(selectedWeaponId))
            {
                Button button = itemButtonPrefab != null ? Instantiate(itemButtonPrefab, listRoot) : CreateItemButton(listRoot);
                Text label = button.GetComponentInChildren<Text>();
                bool owned = profile != null && profile.Owns(item.id);
                if (label != null)
                    label.text = item.displayName + (owned ? "  [OWNED]" : "  -  " + item.price + " G");
                string itemId = item.id;
                button.onClick.AddListener(() => ChooseItem(itemId));
            }
        }

        private void ChooseItem(string cosmeticId)
        {
            if (profile == null) return;
            CosmeticItem item = CosmeticsCatalog.Find(cosmeticId);
            if (item == null) return;

            if (!profile.Owns(item.id))
            {
                if (!profile.Unlock(item.id, item.price))
                {
                    SetStatus("Not enough Gold");
                    RefreshWallet();
                    return;
                }
            }

            if (selectedWeapon != null && selectedWeapon.ApplySkin(item.id))
                SetStatus("Equipped: " + item.displayName);
            else
                SetStatus("Owned: " + item.displayName + " — connect its weapon model to equip");

            BuildList();
            RefreshWallet();
        }

        private Button CreateItemButton(Transform parent)
        {
            GameObject buttonObject = new GameObject("Cosmetic Item Button",
                typeof(RectTransform), typeof(CanvasRenderer), typeof(Image), typeof(Button), typeof(LayoutElement));
            buttonObject.transform.SetParent(parent, false);
            Image background = buttonObject.GetComponent<Image>();
            background.color = new Color(0.12f, 0.16f, 0.20f, 0.98f);
            Button button = buttonObject.GetComponent<Button>();
            button.targetGraphic = background;
            LayoutElement layout = buttonObject.GetComponent<LayoutElement>();
            layout.preferredHeight = 58f;
            layout.minHeight = 58f;

            GameObject labelObject = new GameObject("Label", typeof(RectTransform), typeof(CanvasRenderer), typeof(Text));
            labelObject.transform.SetParent(buttonObject.transform, false);
            RectTransform rect = labelObject.GetComponent<RectTransform>();
            rect.anchorMin = Vector2.zero;
            rect.anchorMax = Vector2.one;
            rect.offsetMin = new Vector2(18f, 2f);
            rect.offsetMax = new Vector2(-12f, -2f);
            Text text = labelObject.GetComponent<Text>();
            text.font = Resources.GetBuiltinResource<Font>("Arial.ttf");
            text.fontSize = 20;
            text.color = Color.white;
            text.alignment = TextAnchor.MiddleLeft;
            text.horizontalOverflow = HorizontalWrapMode.Wrap;
            text.verticalOverflow = VerticalWrapMode.Truncate;
            return button;
        }

        private void RefreshWallet()
        {
            if (goldLabel != null && profile != null)
                goldLabel.text = profile.Gold.ToString("N0") + " G";
        }

        private void SetStatus(string value)
        {
            if (statusLabel != null) statusLabel.text = value;
        }
    }
}