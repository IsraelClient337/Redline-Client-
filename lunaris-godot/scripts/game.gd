extends Node3D

const PLAYER_SCRIPT = preload("res://scripts/player.gd")
const BOT_SCRIPT = preload("res://scripts/bot.gd")
const WEAPON_SCRIPT = preload("res://scripts/weapon.gd")
const PROFILE_SCRIPT = preload("res://scripts/profile.gd")
var player: CharacterBody3D
var profile: Node
var weapon: Node3D
var hud: CanvasLayer
var health := 100.0
var kills := 0
var ammo_label: Label
var status_label: Label
var joystick_origin := Vector2.ZERO
var joystick_touch := -1
var look_touch := -1
var fire_held := false
var bots: Array[Node] = []
var skin_index := 0
var skins := ["Default", "Crimson", "Neon", "Gold", "Frost", "Camo"]

func _ready() -> void:
    Engine.max_fps = 90
    DisplayServer.window_set_mode(DisplayServer.WINDOW_MODE_FULLSCREEN)
    profile = PROFILE_SCRIPT.new()
    add_child(profile)
    _build_world()
    _build_player()
    _build_bots()
    _build_hud()

func _material(color: Color, roughness := 0.8, metallic := 0.0) -> StandardMaterial3D:
    var mat := StandardMaterial3D.new()
    mat.albedo_color = color
    mat.roughness = roughness
    mat.metallic = metallic
    return mat

func _box(parent: Node3D, pos: Vector3, size: Vector3, color: Color, collision := true) -> MeshInstance3D:
    var body := StaticBody3D.new() if collision else Node3D.new()
    parent.add_child(body)
    body.position = pos
    var mesh := MeshInstance3D.new()
    var shape := BoxMesh.new()
    shape.size = size
    mesh.mesh = shape
    mesh.material_override = _material(color)
    body.add_child(mesh)
    if collision:
        var col := CollisionShape3D.new()
        var box_shape := BoxShape3D.new()
        box_shape.size = size
        col.shape = box_shape
        body.add_child(col)
    return mesh

func _build_world() -> void:
    var env := WorldEnvironment.new()
    var environment := Environment.new()
    environment.background_mode = Environment.BG_SKY
    environment.sky = Sky.new()
    environment.sky.sky_material = ProceduralSkyMaterial.new()
    environment.ambient_light_source = Environment.AMBIENT_SOURCE_COLOR
    environment.ambient_light_color = Color(0.48, 0.52, 0.58)
    environment.ambient_light_energy = 0.55
    env.environment = environment
    add_child(env)
    var sun := DirectionalLight3D.new()
    sun.rotation_degrees = Vector3(-48, -32, 0)
    sun.light_energy = 1.25
    add_child(sun)
    _box(self, Vector3(0, -0.5, 0), Vector3(72, 1, 72), Color(0.12, 0.14, 0.16))
    for x in [-34.0, 34.0]:
        _box(self, Vector3(x, 3, 0), Vector3(1, 6, 70), Color(0.20, 0.23, 0.25))
    for z in [-34.0, 34.0]:
        _box(self, Vector3(0, 3, z), Vector3(70, 6, 1), Color(0.20, 0.23, 0.25))
    _box(self, Vector3(0, 0.15, -25), Vector3(24, 0.3, 10), Color(0.25, 0.27, 0.28))
    for i in range(8):
        var x := -22.0 + float(i % 4) * 14.0
        var z := -10.0 + float(i / 4) * 18.0
        _box(self, Vector3(x, 1.0, z), Vector3(4.0, 2.0, 3.0), Color(0.28, 0.31, 0.32))
    for i in range(6):
        _box(self, Vector3(-25 + i * 10, 0.7, 24), Vector3(5, 1.4, 2), Color(0.34, 0.20, 0.08))

func _build_player() -> void:
    player = CharacterBody3D.new()
    player.set_script(PLAYER_SCRIPT)
    player.position = Vector3(0, 1.2, 12)
    add_child(player)
    var capsule := CapsuleShape3D.new()
    capsule.radius = 0.38
    capsule.height = 1.8
    var col := CollisionShape3D.new()
    col.shape = capsule
    player.add_child(col)
    var camera := Camera3D.new()
    camera.name = "Camera3D"
    camera.position.y = 0.55
    camera.fov = 78
    player.add_child(camera)
    camera.current = true
    weapon = Node3D.new()
    weapon.set_script(WEAPON_SCRIPT)
    camera.add_child(weapon)
    weapon.position = Vector3(0.28, -0.25, -0.55)
    _box(weapon, Vector3(0, 0, 0), Vector3(0.18, 0.16, 0.55), Color(0.12, 0.14, 0.17), false)
    _box(weapon, Vector3(0, -0.10, -0.12), Vector3(0.13, 0.23, 0.16), Color(0.08, 0.09, 0.1), false)
    weapon.apply_skin(profile.equipped_skin)

func _build_bots() -> void:
    for i in range(5):
        var bot := CharacterBody3D.new()
        bot.set_script(BOT_SCRIPT)
        bot.position = Vector3(-18 + i * 9, 1.0, -14 - (i % 2) * 7)
        bot.target = player
        bot.team = "T" if i % 2 == 0 else "CT"
        add_child(bot)
        var col := CollisionShape3D.new()
        var shape := CapsuleShape3D.new()
        shape.radius = 0.42
        shape.height = 1.8
        col.shape = shape
        bot.add_child(col)
        var body := MeshInstance3D.new()
        var capsule_mesh := CapsuleMesh.new()
        capsule_mesh.radius = 0.42
        capsule_mesh.height = 1.8
        body.mesh = capsule_mesh
        body.material_override = _material(Color(0.28, 0.34, 0.40) if bot.team == "CT" else Color(0.46, 0.25, 0.13))
        bot.add_child(body)
        bot.died.connect(_on_bot_died)
        bots.append(bot)

func _build_hud() -> void:
    hud = CanvasLayer.new()
    add_child(hud)
    var root := Control.new()
    root.set_anchors_and_offsets_preset(Control.PRESET_FULL_RECT)
    hud.add_child(root)
    var top := Label.new()
    top.position = Vector2(24, 18)
    top.add_theme_font_size_override("font_size", 24)
    root.add_child(top)
    top.text = "LUNARIS  |  TRAINING"
    status_label = Label.new()
    status_label.position = Vector2(24, 54)
    status_label.add_theme_font_size_override("font_size", 18)
    root.add_child(status_label)
    ammo_label = Label.new()
    ammo_label.anchor_left = 1
    ammo_label.anchor_right = 1
    ammo_label.offset_left = -210
    ammo_label.offset_top = -70
    ammo_label.offset_right = -24
    ammo_label.offset_bottom = -24
    ammo_label.add_theme_font_size_override("font_size", 24)
    ammo_label.horizontal_alignment = HORIZONTAL_ALIGNMENT_RIGHT
    root.add_child(ammo_label)
    var cross := Label.new()
    cross.text = "+"
    cross.set_anchors_and_offsets_preset(Control.PRESET_CENTER)
    cross.position = Vector2(-10, -22)
    cross.add_theme_font_size_override("font_size", 32)
    root.add_child(cross)
    _add_button(root, "FIRE", Vector2(-155, -185), Vector2(128, 92), func(): player.shoot())
    _add_button(root, "AIM", Vector2(-300, -115), Vector2(100, 72), func(): player.set_aim(not player.aiming))
    _add_button(root, "JUMP", Vector2(-155, -85), Vector2(110, 68), func(): player.jump())
    _add_button(root, "CROUCH", Vector2(-280, -30), Vector2(110, 62), func(): player.set_crouch(not player.crouching))
    _add_button(root, "RELOAD", Vector2(-155, -30), Vector2(110, 62), func(): weapon.reload_weapon())
    _add_button(root, "SKIN", Vector2(24, 100), Vector2(110, 54), _cycle_skin)
    _add_button(root, "PROFILE", Vector2(24, 164), Vector2(110, 54), _show_profile)
    _refresh_hud()
    get_viewport().size_changed.connect(_layout_hud)

func _add_button(root: Control, label: String, offset: Vector2, size: Vector2, callback: Callable) -> void:
    var button := Button.new()
    button.text = label
    button.size = size
    button.position = Vector2(get_viewport_rect().size.x + offset.x, get_viewport_rect().size.y + offset.y)
    button.anchor_left = 1.0
    button.anchor_right = 1.0
    button.anchor_top = 1.0
    button.anchor_bottom = 1.0
    button.add_theme_font_size_override("font_size", 17)
    button.modulate = Color(1, 1, 1, 0.82)
    button.pressed.connect(callback)
    root.add_child(button)

func _layout_hud() -> void:
    for child in hud.get_child(0).get_children():
        if child is Button:
            var b: Button = child
            b.position = Vector2(get_viewport_rect().size.x + b.position.x - 1280, get_viewport_rect().size.y + b.position.y - 720)

func _input(event: InputEvent) -> void:
    if event is InputEventScreenTouch:
        if event.pressed:
            if event.position.x < get_viewport_rect().size.x * 0.42 and joystick_touch == -1:
                joystick_touch = event.index
                joystick_origin = event.position
            elif look_touch == -1:
                look_touch = event.index
        else:
            if event.index == joystick_touch:
                joystick_touch = -1
                player.set_move(Vector2.ZERO)
            if event.index == look_touch:
                look_touch = -1
    elif event is InputEventScreenDrag:
        if event.index == joystick_touch:
            var delta := (event.position - joystick_origin) / 90.0
            player.set_move(Vector2(delta.x, delta.y))
        elif event.index == look_touch:
            player.add_look(event.relative)
    elif event is InputEventMouseMotion and not OS.has_feature("mobile"):
        if Input.mouse_mode == Input.MOUSE_MODE_CAPTURED:
            player.add_look(event.relative)

func _process(_delta: float) -> void:
    _refresh_hud()

func _refresh_hud() -> void:
    if not is_instance_valid(status_label):
        return
    status_label.text = "HP %d   KILLS %d   GOLD %d" % [int(health), kills, profile.gold]
    ammo_label.text = "%d / %d" % [weapon.ammo, weapon.reserve_ammo]

func take_damage(amount: float) -> void:
    health = maxf(0.0, health - amount)
    if health <= 0.0:
        health = 100.0
        profile.deaths += 1
        profile.save_profile()
        player.global_position = Vector3(0, 1.2, 12)

func _on_bot_died(bot: Node) -> void:
    kills += 1
    profile.add_kill()
    await get_tree().create_timer(2.0).timeout
    if is_inside_tree():
        _respawn_bot()

func _respawn_bot() -> void:
    var bot := CharacterBody3D.new()
    bot.set_script(BOT_SCRIPT)
    bot.position = Vector3(randf_range(-24, 24), 1.0, randf_range(-25, -8))
    bot.target = player
    bot.team = "T"
    add_child(bot)
    var col := CollisionShape3D.new()
    var shape := CapsuleShape3D.new()
    shape.radius = 0.42
    shape.height = 1.8
    col.shape = shape
    bot.add_child(col)
    var body := MeshInstance3D.new()
    var mesh := CapsuleMesh.new()
    mesh.radius = 0.42
    mesh.height = 1.8
    body.mesh = mesh
    body.material_override = _material(Color(0.46, 0.25, 0.13))
    bot.add_child(body)
    bot.died.connect(_on_bot_died)
    bots.append(bot)

func _cycle_skin() -> void:
    skin_index = (skin_index + 1) % skins.size()
    var selected := skins[skin_index]
    var prices := {"Default": 0, "Crimson": 0, "Neon": 60, "Gold": 100, "Frost": 80, "Camo": 40}
    if profile.buy_skin(selected, int(prices[selected])):
        weapon.apply_skin(selected)
    else:
        status_label.text = "NOT ENOUGH GOLD"

func _show_profile() -> void:
    status_label.text = "PROFILE  K/D %d/%d  WINS %d  RANK %s" % [profile.kills, profile.deaths, profile.wins, profile.rank_for("Duel")]
