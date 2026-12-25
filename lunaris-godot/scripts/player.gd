extends CharacterBody3D
class_name LunarisPlayer

@export var move_speed := 6.2
@export var acceleration := 18.0
@export var look_sensitivity := 0.0025
@export var jump_velocity := 7.0
@onready var camera: Camera3D = $Camera3D
var mobile_move := Vector2.ZERO
var mobile_look := Vector2.ZERO
var aiming := false
var crouching := false
var health := 100.0
var weapon: Node

func _ready() -> void:
    Input.mouse_mode = Input.MOUSE_MODE_CAPTURED

func _physics_process(delta: float) -> void:
    var input_vec := mobile_move
    if not OS.has_feature("mobile"):
        input_vec = Input.get_vector("move_left", "move_right", "move_forward", "move_back")
    var direction := (transform.basis * Vector3(input_vec.x, 0, input_vec.y)).normalized()
    var target_speed := move_speed * (0.58 if crouching else 1.0)
    velocity.x = move_toward(velocity.x, direction.x * target_speed, acceleration * delta)
    velocity.z = move_toward(velocity.z, direction.z * target_speed, acceleration * delta)
    if not is_on_floor():
        velocity.y -= 24.0 * delta
    elif Input.is_action_just_pressed("jump"):
        velocity.y = jump_velocity
    move_and_slide()
    if mobile_look.length_squared() > 0.0:
        rotate_y(-mobile_look.x * look_sensitivity)
        camera.rotate_x(-mobile_look.y * look_sensitivity)
        camera.rotation.x = clampf(camera.rotation.x, deg_to_rad(-82), deg_to_rad(82))
        mobile_look = Vector2.ZERO

func add_look(delta_pixels: Vector2) -> void:
    mobile_look += delta_pixels

func set_move(value: Vector2) -> void:
    mobile_move = value.limit_length(1.0)

func set_aim(value: bool) -> void:
    aiming = value
    camera.fov = 58.0 if aiming else 78.0

func set_crouch(value: bool) -> void:
    crouching = value
    camera.position.y = 1.05 if crouching else 1.62

func jump() -> void:
    if is_on_floor():
        velocity.y = jump_velocity

func shoot() -> void:
    if weapon and weapon.has_method("shoot"):
        weapon.call("shoot", camera)

func take_damage(amount: float) -> void:
    health = maxf(0.0, health - amount)
    if health <= 0.0:
        health = 100.0
        global_position = Vector3(0, 1.2, 12)
