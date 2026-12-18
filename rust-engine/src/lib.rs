use std::ffi::c_void;

type JNIEnv = *mut c_void;
type JClass = *mut c_void;
type JLong = i64;
type JInt = i32;

// Small batched integer kernel. Called only by explicit diagnostics, never per frame.
#[no_mangle]
pub extern "system" fn Java_dev_redline_client_RedlineRustEngine_nativeCompute(
    _env: JNIEnv,
    _class: JClass,
    seed: JLong,
    iterations: JInt,
) -> JLong {
    let mut value = seed as u64;
    let count = iterations.clamp(1, 5_000_000) as u32;

    for i in 0..count {
        value ^= value.wrapping_shl(13);
        value ^= value.wrapping_shr(7);
        value ^= value.wrapping_shl(17);
        value = value.wrapping_add((i as u64).wrapping_mul(0x9E37_79B9_7F4A_7C15));
    }

    value as JLong
}
