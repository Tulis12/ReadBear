from pathlib import Path
from PIL import Image

metadata = Path("fastlane/metadata/android")

for language in metadata.iterdir():
    directory = language / "images/phoneScreenshots"

    if not directory.is_dir():
        continue

    for file in directory.iterdir():
        if not file.is_file() or file.suffix.lower() != ".png":
            continue

        output = file.with_suffix(".jpg")

        with Image.open(file) as img:
            img.convert("RGB").save(
                output,
                "JPEG",
                quality=85,
                optimize=True
            )

        file.unlink()
        print(f"{language.name}: {file.name} -> {output.name}")