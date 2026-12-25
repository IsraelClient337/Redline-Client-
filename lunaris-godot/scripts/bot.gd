extends CharacterBody3D
class_name LunarisBot

signal died(bot: LunarisBot)
@export var health := 100.0
@export var move_speed := 2.6
@export var attack_range := 13.0
@export var damage_per_hit := 8.0
var target: Node3D
var attack_cooldown := 0.0
var alive := true
var team := "T"

func _physics_process(delta: float) -> void:
    if not alive or not is_instance_valid(target):
        return
    attack_cooldown = maxf(0.0, attack_cooldown - delta)
    var offset := target.global_position - global_position
    offset.y = 0.0
    var distance := offset.length()
    if distance > 2.8:
        var dir := offset.normalized()
        velocity.x = dir.x * move_speed
        velocity.z = dir.z * move_speed
        if dir.length_squared() > 0.01:
            look_at(global_position + dir, Vector3.UP)
    else:
        velocity.x = move_toward(velocity.x, 0.0, 10.0 * delta)
        velocity.z = move_toward(velocity.z, 0.0, 10.0 * delta)
    if not is_on_floor():
        velocity.y -= 24.0 * delta
    move_and_slide()
    if distance <= attack_range and attack_cooldown <= 0.0:
        attack_cooldown = 1.1
        if target.has_method("take_damage"):
            target.call("take_damage", damage_per_hit)

func take_damage(amount: float) -> void:
    if not alive:
        return
    health -= amount
    if health <= 0.0:
        alive = false
        died.emit(self)
        queue_free()
