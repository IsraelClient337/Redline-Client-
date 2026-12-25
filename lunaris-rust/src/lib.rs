use bevy::prelude::*;
use bevy::input::mouse::MouseMotion;

const PLAYER_SPEED: f32 = 5.0;
const LOOK_SPEED: f32 = 0.003;
const BOT_SPEED: f32 = 1.15;

#[derive(Component)]
struct Player;

#[derive(Component)]
struct Bot {
    health: i32,
}

#[derive(Resource, Default)]
struct MatchState {
    kills: u32,
    ammo: u32,
    reserve: u32,
    reloading: bool,
    reload_timer: Timer,
}

#[derive(Resource, Default)]
struct TouchState {
    movement: Vec2,
    look: Vec2,
    firing: bool,
}

pub fn run_game() {
    let mut app = App::new();
    app.add_plugins(DefaultPlugins.set(WindowPlugin {
        primary_window: Some(Window {
            title: "Lunaris FPS".into(),
            resolution: (1280.0, 720.0).into(),
            ..default()
        }),
        ..default()
    }))
    .insert_resource(MatchState {
        ammo: 30,
        reserve: 120,
        reload_timer: Timer::from_seconds(1.35, TimerMode::Once),
        ..default()
    })
    .init_resource::<TouchState>()
    .add_systems(Startup, setup)
    .add_systems(Update, (
        player_control,
        touch_control,
        bot_ai,
        shooting,
        reload_weapon,
        update_hud,
    ));
    app.run();
}

#[cfg_attr(target_os = "android", bevy_main)]
fn main() {
    run_game();
}

fn setup(
    mut commands: Commands,
    mut meshes: ResMut<Assets<Mesh>>,
    mut materials: ResMut<Assets<StandardMaterial>>,
) {
    commands.spawn(DirectionalLightBundle {
        directional_light: DirectionalLight {
            illuminance: 11_000.0,
            shadows_enabled: true,
            ..default()
        },
        transform: Transform::from_xyz(-4.0, 8.0, 3.0)
            .looking_at(Vec3::ZERO, Vec3::Y),
        ..default()
    });

    commands.spawn(PbrBundle {
        mesh: meshes.add(Plane3d::default().mesh().size(60.0, 60.0)),
        material: materials.add(Color::srgb(0.12, 0.15, 0.17)),
        ..default()
    });

    let wall_material = materials.add(Color::srgb(0.23, 0.27, 0.30));
    for (x, z, sx, sz) in [
        (0.0, -12.0, 24.0, 1.0),
        (0.0, 12.0, 24.0, 1.0),
        (-12.0, 0.0, 1.0, 24.0),
        (12.0, 0.0, 1.0, 24.0),
    ] {
        commands.spawn(PbrBundle {
            mesh: meshes.add(Cuboid::new(sx, 3.0, sz)),
            material: wall_material.clone(),
            transform: Transform::from_xyz(x, 1.5, z),
            ..default()
        });
    }

    let cover = materials.add(Color::srgb(0.32, 0.35, 0.36));
    for (x, z) in [(-4.0, -4.0), (4.0, -2.0), (-2.0, 5.0), (6.0, 6.0)] {
        commands.spawn(PbrBundle {
            mesh: meshes.add(Cuboid::new(2.0, 1.5, 2.0)),
            material: cover.clone(),
            transform: Transform::from_xyz(x, 0.75, z),
            ..default()
        });
    }

    let player = commands.spawn((
        Player,
        SpatialBundle {
            transform: Transform::from_xyz(0.0, 1.7, 8.0),
            ..default()
        },
    )).id();

    commands.entity(player).with_children(|parent| {
        parent.spawn(Camera3dBundle {
            transform: Transform::from_xyz(0.0, 0.0, 0.0),
            ..default()
        });
        parent.spawn(PbrBundle {
            mesh: meshes.add(Cuboid::new(0.18, 0.16, 0.72)),
            material: materials.add(Color::srgb(0.055, 0.06, 0.07)),
            transform: Transform::from_xyz(0.28, -0.22, -0.48),
            ..default()
        });
    });

    let bot_material = materials.add(Color::srgb(0.72, 0.12, 0.10));
    for (x, z) in [(-7.0, -7.0), (0.0, -9.0), (7.0, -6.0), (-6.0, 2.0), (7.0, 4.0)] {
        commands.spawn((
            Bot { health: 100 },
            PbrBundle {
                mesh: meshes.add(Capsule3d::new(0.38, 1.0)),
                material: bot_material.clone(),
                transform: Transform::from_xyz(x, 0.9, z),
                ..default()
            },
        ));
    }

    commands.spawn(TextBundle::from_section(
        "LUNARIS FPS  |  AMMO 30/120  |  KILLS 0",
        TextStyle { font_size: 22.0, color: Color::WHITE, ..default() },
    ).with_style(Style {
        position_type: PositionType::Absolute,
        top: Val::Px(18.0),
        left: Val::Px(20.0),
        ..default()
    }));
}

fn player_control(
    time: Res<Time>,
    keys: Res<ButtonInput<KeyCode>>,
    mut mouse: EventReader<MouseMotion>,
    mut player: Query<&mut Transform, With<Player>>,
    mut camera: Query<&mut Transform, (With<Camera3d>, Without<Player>)>,
) {
    let Ok(mut body) = player.get_single_mut() else { return; };
    let mut movement = Vec3::ZERO;
    if keys.pressed(KeyCode::KeyW) { movement.z -= 1.0; }
    if keys.pressed(KeyCode::KeyS) { movement.z += 1.0; }
    if keys.pressed(KeyCode::KeyA) { movement.x -= 1.0; }
    if keys.pressed(KeyCode::KeyD) { movement.x += 1.0; }
    let forward = body.rotation * Vec3::NEG_Z;
    let right = body.rotation * Vec3::X;
    body.translation += (forward * movement.z + right * movement.x).normalize_or_zero()
        * PLAYER_SPEED * time.delta_seconds();

    let mut delta = Vec2::ZERO;
    for event in mouse.read() { delta += event.delta; }
    body.rotate_y(-delta.x * LOOK_SPEED * 60.0);
    if let Ok(mut cam) = camera.get_single_mut() {
        cam.rotate_local_x((-delta.y * LOOK_SPEED * 60.0).clamp(-0.12, 0.12));
    }
}

fn touch_control(
    time: Res<Time>,
    touches: Res<Touches>,
    windows: Query<&Window, With<PrimaryWindow>>,
    mut state: ResMut<TouchState>,
    mut player: Query<&mut Transform, With<Player>>,
) {
    state.movement = Vec2::ZERO;
    state.look = Vec2::ZERO;
    state.firing = false;
    let size = windows.get_single().map(|w| Vec2::new(w.width(), w.height())).unwrap_or(Vec2::new(1280.0, 720.0));
    for touch in touches.iter() {
        let p = touch.position();
        if p.x < size.x * 0.48 {
            let center = Vec2::new(size.x * 0.22, size.y * 0.72);
            state.movement = ((p - center) / 90.0).clamp_length_max(1.0);
        } else if p.x > size.x * 0.84 && p.y > size.y * 0.68 {
            state.firing = true;
        } else {
            state.look += touch.delta();
        }
    }
    if let Ok(mut body) = player.get_single_mut() {
        let forward = body.rotation * Vec3::NEG_Z;
        let right = body.rotation * Vec3::X;
        body.translation += (forward * -state.movement.y + right * state.movement.x)
            * PLAYER_SPEED * time.delta_seconds();
        body.rotate_y(-state.look.x * LOOK_SPEED);
    }
}

fn bot_ai(
    time: Res<Time>,
    player: Query<&Transform, (With<Player>, Without<Bot>)>,
    mut bots: Query<&mut Transform, With<Bot>>,
) {
    let Ok(player) = player.get_single() else { return; };
    for mut bot in &mut bots {
        let mut direction = player.translation - bot.translation;
        direction.y = 0.0;
        let distance = direction.length();
        if distance > 1.8 {
            let dir = direction.normalize_or_zero();
            bot.translation += dir * BOT_SPEED * time.delta_seconds();
            bot.look_to(dir, Vec3::Y);
        }
    }
}

fn shooting(
    mouse: Res<ButtonInput<MouseButton>>,
    keys: Res<ButtonInput<KeyCode>>,
    touch: Res<TouchState>,
    mut state: ResMut<MatchState>,
    player: Query<&Transform, With<Player>>,
    mut bots: Query<(Entity, &mut Bot, &Transform)>,
    mut commands: Commands,
) {
    let fire = mouse.just_pressed(MouseButton::Left) || keys.just_pressed(KeyCode::Space) || touch.firing;
    if !fire || state.ammo == 0 || state.reloading { return; }
    let Ok(player) = player.get_single() else { return; };
    state.ammo -= 1;
    let origin = player.translation;
    let direction = player.rotation * Vec3::NEG_Z;
    let mut nearest: Option<(Entity, f32)> = None;
    for (entity, _, transform) in &mut bots {
        let to_target = transform.translation + Vec3::Y * 0.4 - origin;
        let distance = to_target.length();
        let alignment = direction.dot(to_target.normalize_or_zero());
        if alignment > 0.985 && distance < 35.0 {
            if nearest.map_or(true, |(_, best)| distance < best) {
                nearest = Some((entity, distance));
            }
        }
    }
    if let Some((entity, _)) = nearest {
        if let Ok((_, mut bot, _)) = bots.get_mut(entity) {
            bot.health -= 50;
            if bot.health <= 0 {
                commands.entity(entity).despawn_recursive();
                state.kills += 1;
            }
        }
    }
}

fn reload_weapon(
    time: Res<Time>,
    keys: Res<ButtonInput<KeyCode>>,
    mut state: ResMut<MatchState>,
) {
    if keys.just_pressed(KeyCode::KeyR) && state.ammo < 30 && state.reserve > 0 {
        state.reloading = true;
        state.reload_timer.reset();
    }
    if state.reloading {
        state.reload_timer.tick(time.delta());
        if state.reload_timer.finished() {
            let needed = 30 - state.ammo;
            let loaded = needed.min(state.reserve);
            state.ammo += loaded;
            state.reserve -= loaded;
            state.reloading = false;
        }
    }
}

fn update_hud(state: Res<MatchState>, mut text: Query<&mut Text>) {
    for mut hud in &mut text {
        hud.sections[0].value = format!(
            "LUNARIS FPS  |  AMMO {}/{}{}  |  KILLS {}",
            state.ammo, state.reserve,
            if state.reloading { "  RELOADING" } else { "" },
            state.kills
        );
    }
}
