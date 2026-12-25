using System.Collections.Generic;
using UnityEngine;

namespace LunarisFPS
{
    public static class CosmeticsCatalog
    {
        private static readonly List<CosmeticItem> Items = new List<CosmeticItem>
        {
            new CosmeticItem("ak_neon_rift","Neon Rift","ak47",CosmeticRarity.Epic,1800,new Color(0.18f,0.9f,0.95f)),
            new CosmeticItem("ak_crimson_fang","Crimson Fang","ak47",CosmeticRarity.Legendary,3200,new Color(0.85f,0.08f,0.12f)),
            new CosmeticItem("ak_royal_gold","Royal Gold","ak47",CosmeticRarity.Mythic,5200,new Color(1f,0.68f,0.12f)),
            new CosmeticItem("ak_frostbite","Frostbite","ak47",CosmeticRarity.Rare,1200,new Color(0.48f,0.78f,1f)),
            new CosmeticItem("ak_emerald","Emerald Circuit","ak47",CosmeticRarity.Epic,2100,new Color(0.12f,0.8f,0.42f)),
            new CosmeticItem("m4_abyss","Abyss","m4",CosmeticRarity.Rare,1300,new Color(0.12f,0.2f,0.55f)),
            new CosmeticItem("m4_sunset","Sunset Drive","m4",CosmeticRarity.Epic,2200,new Color(1f,0.35f,0.12f)),
            new CosmeticItem("m4_ghost","Ghost Protocol","m4",CosmeticRarity.Legendary,3500,new Color(0.72f,0.78f,0.85f)),
            new CosmeticItem("awp_polar","Polar Strike","awp",CosmeticRarity.Epic,2400,new Color(0.35f,0.8f,1f)),
            new CosmeticItem("awp_venom","Venom","awp",CosmeticRarity.Legendary,3900,new Color(0.3f,0.9f,0.18f)),
            new CosmeticItem("awp_obsidian","Obsidian","awp",CosmeticRarity.Mythic,5600,new Color(0.16f,0.12f,0.22f)),
            new CosmeticItem("deagle_bloodline","Bloodline","deagle",CosmeticRarity.Rare,1400,new Color(0.65f,0.06f,0.12f)),
            new CosmeticItem("deagle_solar","Solar Flare","deagle",CosmeticRarity.Epic,2300,new Color(1f,0.72f,0.16f)),
            new CosmeticItem("usp_spectre","Spectre","usp",CosmeticRarity.Rare,1100,new Color(0.35f,0.38f,0.48f)),
            new CosmeticItem("usp_ice","Ice Vein","usp",CosmeticRarity.Epic,1900,new Color(0.45f,0.88f,1f)),
            new CosmeticItem("knife_carbon","Carbon Edge","knife",CosmeticRarity.Epic,2800,new Color(0.12f,0.14f,0.18f)),
            new CosmeticItem("knife_ruby","Ruby Fang","knife",CosmeticRarity.Mythic,6500,new Color(0.9f,0.04f,0.12f)),
            new CosmeticItem("knife_sapphire","Sapphire Edge","knife",CosmeticRarity.Legendary,4800,new Color(0.08f,0.35f,1f)),
            new CosmeticItem("gloves_ember","Ember Gloves","gloves",CosmeticRarity.Epic,2600,new Color(0.9f,0.2f,0.06f)),
            new CosmeticItem("gloves_arctic","Arctic Gloves","gloves",CosmeticRarity.Legendary,4100,new Color(0.55f,0.82f,1f))
        };

        public static IReadOnlyList<CosmeticItem> All => Items;
        public static CosmeticItem Find(string id) => Items.Find(x => x.id == id);
        public static IReadOnlyList<CosmeticItem> ForWeapon(string weaponId) =>
            Items.FindAll(x => x.weaponId == weaponId);
    }
}