from pathlib import Path

from PIL import Image

source = Path("fastlane/metadata/android/en-US/images/phoneScreenshots")
destination = Path("fastlane/assets/screenshots")
destination.mkdir(exist_ok=True)

for file in source.iterdir():
    if not file.is_file():
        continue

    try:
        with Image.open(file) as img:
            img = img.convert("RGB")

            width = int(img.width * (600 / img.height))
            img = img.resize((width, 600), Image.Resampling.LANCZOS)

            output = destination / f"{file.stem}.jpg"
            img.save(output, "JPEG", quality=85, optimize=True)

    except Exception as e:
        print(f"Skipped: {file.name} ({e})")
