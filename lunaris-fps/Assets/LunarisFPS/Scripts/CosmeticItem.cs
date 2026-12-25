using System;
using UnityEngine;

namespace LunarisFPS
{
    public enum CosmeticRarity { Common, Uncommon, Rare, Epic, Legendary, Mythic }

    [Serializable]
    public sealed class CosmeticItem
    {
        public string id;
        public string displayName;
        public string weaponId;
        public CosmeticRarity rarity;
        public int price;
        public Color tint = Color.white;

        public CosmeticItem(string id, string name, string weapon, CosmeticRarity rarity, int price, Color tint)
        {
            this.id = id;
            displayName = name;
            weaponId = weapon;
            this.rarity = rarity;
            this.price = price;
            this.tint = tint;
        }
    }
}