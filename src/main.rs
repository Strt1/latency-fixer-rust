mod kernel_api;
mod optimizer;

fn main() {
    println!("--- Latency Fixer Daemon Starting ---");
    optimizer::apply_low_latency();
    println!("Service is now running in background.");
}
