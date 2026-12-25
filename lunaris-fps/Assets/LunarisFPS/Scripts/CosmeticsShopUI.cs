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
                Button button = Instantiate(itemButtonPrefab, listRoot);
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