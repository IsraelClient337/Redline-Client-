extends Node3D
class_name LunarisWeapon

@export var damage := 34.0
@export var fire_rate := 0.105
@export var magazine_size := 30
@export var reserve_ammo := 120
var ammo := 30
var cooldown := 0.0
var reloading := false
var recoil := 0.0
var skin_colors := {
    "Default": Color(0.12, 0.14, 0.17),
    "Crimson": Color(0.65, 0.04, 0.08),
    "Neon": Color(0.05, 0.85, 0.72),
    "Gold": Color(0.95, 0.62, 0.08),
    "Frost": Color(0.55, 0.82, 1.0),
    "Camo": Color(0.24, 0.34, 0.19)
}

func _process(delta: float) -> void:
    cooldown = maxf(0.0, cooldown - delta)
    recoil = move_toward(recoil, 0.0, delta * 5.0)

func shoot(view_camera: Camera3D) -> void:
    if cooldown > 0.0 or reloading or ammo <= 0:
        return
    cooldown = fire_rate
    ammo -= 1
    recoil = minf(recoil + 0.035, 0.18)
    var origin := view_camera.global_position
    var direction := -view_camera.global_transform.basis.z
    var query := PhysicsRayQueryParameters3D.create(origin, origin + direction * 120.0)
    var player_root := get_parent().get_parent()
    query.exclude = [player_root.get_rid()]
    var hit := view_camera.get_world_3d().direct_space_state.intersect_ray(query)
    if not hit.is_empty():
        var collider: Object = hit.collider
        if collider and collider.has_method("take_damage"):
            collider.call("take_damage", damage)

func reload_weapon() -> void:
    if reloading or ammo == magazine_size or reserve_ammo <= 0:
        return
    reloading = true
    await get_tree().create_timer(1.65).timeout
    var needed := magazine_size - ammo
    var loaded := mini(needed, reserve_ammo)
    ammo += loaded
    reserve_ammo -= loaded
    reloading = false

func apply_skin(skin: String) -> void:
    var color: Color = skin_colors.get(skin, skin_colors["Default"])
    for child in get_children():
        if child is MeshInstance3D:
            var mat := StandardMaterial3D.new()
            mat.albedo_color = color
            mat.metallic = 0.72
            mat.roughness = 0.28
            child.material_override = mat
