use crate::kernel_api::write_sysfs;

pub fn apply_low_latency() {
    println!("Applying Low Latency Tweaks...");

    // 1. Set CPU Governor ke 'performance' untuk semua core
    for i in 0..16 { // Asumsi max 16 cores
        write_sysfs(&format!("/sys/devices/system/cpu/cpu{}/cpufreq/scaling_governor", i), "performance");
    }

    // 2. Optimasi I/O Scheduler (mengurangi lag disk/emmc)
    write_sysfs("/sys/block/mmcblk0/queue/scheduler", "noop");

    // 3. VM Tuning: Mengurangi swapping agar tidak frame drop
    write_sysfs("/proc/sys/vm/swappiness", "10");
    write_sysfs("/proc/sys/vm/vfs_cache_pressure", "50");

    println!("Latency tweaks applied successfully!");
}
