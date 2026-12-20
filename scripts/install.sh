#!/system/bin/sh
# Install binary to system path
cp /sdcard/latency-fixer /system/bin/latency-fixer
chmod 755 /system/bin/latency-fixer

# Create a boot script to run the optimizer on every boot
echo "sh /system/bin/latency-fixer" > /data/adb/post-fs-data.sh
