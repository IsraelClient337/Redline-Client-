extends Node3D

var drone: Node3D
var camera: Camera3D
var speed := 12.0
var touch_target := Vector2.ZERO
var touching := false
var money := 0

func _ready() -> void:
	_build_world()
	_build_drone()
	_build_ui()

func _build_world() -> void:
	var env := WorldEnvironment.new()
	var environment := Environment.new()
	environment.background_mode = Environment.BG_SKY
	environment.sky = Sky.new()
	environment.ambient_light_source = Environment.AMBIENT_SOURCE_COLOR
	environment.ambient_light_color = Color(0.65, 0.72, 0.85)
	environment.ambient_light_energy = 0.8
	env.environment = environment
	add_child(env)

	var sun := DirectionalLight3D.new()
	sun.rotation_degrees = Vector3(-55, -25, 0)
	sun.light_energy = 1.1
	add_child(sun)

	var ground := MeshInstance3D.new()
	var plane := PlaneMesh.new()
	plane.size = Vector2(220, 220)
	ground.mesh = plane
	var ground_mat := StandardMaterial3D.new()
	ground_mat.albedo_color = Color(0.13, 0.17, 0.16)
	ground.material_override = ground_mat
	ground.position.y = -1.0
	add_child(ground)

	for x in range(-5, 6):
		for z in range(-5, 6):
			if abs(x) < 2 and abs(z) < 2:
				continue
			var height := randf_range(5.0, 24.0)
			var building := MeshInstance3D.new()
			var mesh := BoxMesh.new()
			mesh.size = Vector3(randf_range(5.0, 9.0), height, randf_range(5.0, 9.0))
			building.mesh = mesh
			var mat := StandardMaterial3D.new()
			mat.albedo_color = Color(randf_range(0.18, 0.38), randf_range(0.2, 0.4), randf_range(0.28, 0.5))
			building.material_override = mat
			building.position = Vector3(x * 17.0, height * 0.5 - 1.0, z * 17.0)
			add_child(building)

func _build_drone() -> void:
	drone = Node3D.new()
	add_child(drone)
	var body := MeshInstance3D.new()
	var body_mesh := BoxMesh.new()
	body_mesh.size = Vector3(1.5, 0.25, 1.5)
	body.mesh = body_mesh
	var mat := StandardMaterial3D.new()
	mat.albedo_color = Color(0.12, 0.12, 0.14)
	body.material_override = mat
	drone.add_child(body)

	for i in range(4):
		var arm := MeshInstance3D.new()
		var arm_mesh := BoxMesh.new()
		arm_mesh.size = Vector3(1.8, 0.08, 0.12)
		arm.mesh = arm_mesh
		arm.rotation_degrees.y = 45.0 if i % 2 == 0 else -45.0
		drone.add_child(arm)
		var rotor := MeshInstance3D.new()
		var rotor_mesh := CylinderMesh.new()
		rotor_mesh.top_radius = 0.55
		rotor_mesh.bottom_radius = 0.55
		rotor_mesh.height = 0.06
		rotor.mesh = rotor_mesh
		rotor.position = Vector3(0.95 if i < 2 else -0.95, 0.18, 0.95 if i % 2 == 0 else -0.95)
		drone.add_child(rotor)

	drone.position = Vector3(0, 9, 0)
	camera = Camera3D.new()
	camera.position = Vector3(0, 5, 12)
	camera.rotation_degrees = Vector3(-18, 0, 0)
	camera.current = true
	drone.add_child(camera)

func _build_ui() -> void:
	var layer := CanvasLayer.new()
	add_child(layer)
	var panel := PanelContainer.new()
	panel.position = Vector2(18, 18)
	panel.custom_minimum_size = Vector2(250, 72)
	layer.add_child(panel)
	var label := Label.new()
	label.text = "DRONE FLIGHT\nTouch screen to steer • WASD / arrows"
	label.add_theme_font_size_override("font_size", 18)
	panel.add_child(label)

func _input(event: InputEvent) -> void:
	if event is InputEventScreenTouch:
		touching = event.pressed
		touch_target = event.position
	elif event is InputEventScreenDrag:
		touching = true
		touch_target = event.position

func _process(delta: float) -> void:
	if drone == null:
		return
	var direction := Vector3.ZERO
	if Input.is_key_pressed(KEY_W) or Input.is_key_pressed(KEY_UP):
		direction.z -= 1
	if Input.is_key_pressed(KEY_S) or Input.is_key_pressed(KEY_DOWN):
		direction.z += 1
	if Input.is_key_pressed(KEY_A) or Input.is_key_pressed(KEY_LEFT):
		direction.x -= 1
	if Input.is_key_pressed(KEY_D) or Input.is_key_pressed(KEY_RIGHT):
		direction.x += 1
	if touching:
		var center := get_viewport().get_visible_rect().size * 0.5
		direction.x += clamp((touch_target.x - center.x) / center.x, -1.0, 1.0)
		direction.z += clamp((touch_target.y - center.y) / center.y, -1.0, 1.0)
	if direction.length() > 1.0:
		direction = direction.normalized()
	drone.position += Vector3(direction.x, 0, direction.z) * speed * delta
	drone.position.y = 9.0 + sin(Time.get_ticks_msec() / 500.0) * 0.45
	drone.rotation.z = lerp(drone.rotation.z, -direction.x * 0.18, delta * 4.0)
	drone.rotation.x = lerp(drone.rotation.x, direction.z * 0.12, delta * 4.0)
	camera.position = camera.position.lerp(Vector3(0, 5, 12), delta * 2.0)
