extends Node
class_name LunarisProfile

const SAVE_PATH := "user://lunaris_profile.cfg"
var gold: int = 0
var kills: int = 0
var deaths: int = 0
var wins: int = 0
var rating: Dictionary = {"Duel": 0, "Wingman": 0, "Competitive": 0}
var owned_skins: Array[String] = ["Default", "Crimson"]
var equipped_skin := "Default"

func _ready() -> void:
    load_profile()

func add_kill() -> void:
    kills += 1
    gold += 5
    save_profile()

func add_match_win() -> void:
    wins += 1
    gold += 25
    save_profile()

func buy_skin(skin: String, price: int) -> bool:
    if skin in owned_skins:
        equipped_skin = skin
        save_profile()
        return true
    if gold < price:
        return false
    gold -= price
    owned_skins.append(skin)
    equipped_skin = skin
    save_profile()
    return true

func rank_for(mode: String) -> String:
    var points: int = int(rating.get(mode, 0))
    var names := ["Novice", "Bronze I", "Bronze II", "Bronze III", "Silver I", "Silver II", "Silver III", "Gold I", "Gold II", "Gold III", "Platinum I", "Platinum II", "Platinum III", "Diamond I", "Diamond II", "Diamond III", "Master", "Grandmaster", "Legend", "Elite Champion"]
    var index := clampi(int(points / 150), 0, names.size() - 1)
    return names[index]

func save_profile() -> void:
    var cfg := ConfigFile.new()
    cfg.set_value("profile", "gold", gold)
    cfg.set_value("profile", "kills", kills)
    cfg.set_value("profile", "deaths", deaths)
    cfg.set_value("profile", "wins", wins)
    cfg.set_value("profile", "rating", rating)
    cfg.set_value("profile", "owned_skins", owned_skins)
    cfg.set_value("profile", "equipped_skin", equipped_skin)
    cfg.save(SAVE_PATH)

func load_profile() -> void:
    var cfg := ConfigFile.new()
    if cfg.load(SAVE_PATH) != OK:
        return
    gold = int(cfg.get_value("profile", "gold", 0))
    kills = int(cfg.get_value("profile", "kills", 0))
    deaths = int(cfg.get_value("profile", "deaths", 0))
    wins = int(cfg.get_value("profile", "wins", 0))
    rating = cfg.get_value("profile", "rating", rating)
    owned_skins = cfg.get_value("profile", "owned_skins", owned_skins)
    equipped_skin = str(cfg.get_value("profile", "equipped_skin", "Default"))
