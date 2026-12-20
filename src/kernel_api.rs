use std::fs::File;
use std::io::Write;

pub fn write_sysfs(path: &str, value: &str) {
    match File::create(path) {
        Ok(mut file) => {
            if let Err(e) = file.write_all(value.as_bytes()) {
                println!("Error writing to {}: {}", path, e);
            }
        }
        Err(e) => println!("Could not open {}: {}", path, e),
    }
}
