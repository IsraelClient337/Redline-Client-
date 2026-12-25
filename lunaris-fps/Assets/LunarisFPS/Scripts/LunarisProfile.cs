using System;
using System.Collections.Generic;
using UnityEngine;

namespace LunarisFPS
{
    [Serializable]
    internal sealed class LunarisProfileData
    {
        public int gold = 1200;
        public int level = 1;
        public int totalKills;
        public int totalMatches;
        public List<string> ownedCosmetics = new List<string>();
        public List<EquippedCosmetic> equipped = new List<EquippedCosmetic>();
    }

    [Serializable]
    internal sealed class EquippedCosmetic
    {
        public string weaponId;
        public string cosmeticId;
    }

    public sealed class LunarisProfile : MonoBehaviour
    {
        private const string SaveKey = "lunaris.profile.v1";
        [SerializeField] private int startingGold = 1200;
        private LunarisProfileData data;

        public int Gold => data.gold;
        public int Level => data.level;
        public int TotalKills => data.totalKills;
        public int TotalMatches => data.totalMatches;
        public IReadOnlyList<string> OwnedCosmetics => data.ownedCosmetics;

        public event Action Changed;

        private void Awake() => Load();

        public bool SpendGold(int amount)
        {
            if (amount <= 0 || data.gold < amount) return false;
            data.gold -= amount;
            Save();
            return true;
        }

        public void AddGold(int amount)
        {
            if (amount <= 0) return;
            data.gold = Mathf.Min(9999999, data.gold + amount);
            Save();
        }

        public void RecordKill()
        {
            data.totalKills++;
            data.gold += 25;
            Save();
        }

        public void RecordMatch(bool won)
        {
            data.totalMatches++;
            data.gold += won ? 250 : 100;
            Save();
        }

        public bool Owns(string cosmeticId) => data.ownedCosmetics.Contains(cosmeticId);

        public bool Unlock(string cosmeticId, int price)
        {
            if (string.IsNullOrWhiteSpace(cosmeticId) || Owns(cosmeticId) || !SpendGold(price))
                return false;
            data.ownedCosmetics.Add(cosmeticId);
            Save();
            return true;
        }

        public void Equip(string weaponId, string cosmeticId)
        {
            if (!Owns(cosmeticId)) return;
            EquippedCosmetic entry = data.equipped.Find(x => x.weaponId == weaponId);
            if (entry == null)
            {
                entry = new EquippedCosmetic { weaponId = weaponId };
                data.equipped.Add(entry);
            }
            entry.cosmeticId = cosmeticId;
            Save();
        }

        public string GetEquipped(string weaponId)
        {
            EquippedCosmetic entry = data.equipped.Find(x => x.weaponId == weaponId);
            return entry == null ? string.Empty : entry.cosmeticId;
        }

        private void Load()
        {
            string json = PlayerPrefs.GetString(SaveKey, string.Empty);
            data = string.IsNullOrEmpty(json) ? new LunarisProfileData() : JsonUtility.FromJson<LunarisProfileData>(json);
            if (data == null) data = new LunarisProfileData();
            if (data.ownedCosmetics == null) data.ownedCosmetics = new List<string>();
            if (data.equipped == null) data.equipped = new List<EquippedCosmetic>();
            if (data.gold < 0) data.gold = startingGold;
        }

        private void Save()
        {
            PlayerPrefs.SetString(SaveKey, JsonUtility.ToJson(data));
            PlayerPrefs.Save();
            Changed?.Invoke();
        }

        public void ResetLocalProfile()
        {
            data = new LunarisProfileData { gold = startingGold };
            Save();
        }
    }
}