CC = rustc
TARGET = latency-fixer

all:
    $(CC) src/main.rs -o $(TARGET)

clean:
    rm -f $(TARGET)
