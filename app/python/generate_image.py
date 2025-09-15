from craiyon import Craiyon, craiyon_utils
from PIL import Image  # pip install pillow
from io import BytesIO
import base64
import sys
import json

def generate_image(prompt):
    generator = Craiyon()  # Instantiates the API wrapper
    result = generator.generate(prompt)  # Generates 9 images by default
    images = craiyon_utils.encode_base64(result.images)
    
    image_urls = []
    for i in images:
        image = Image.open(BytesIO(base64.decodebytes(i.encode())))
        # Convert to PNG
        image_path = f"image_{i}.png"
        image.save(image_path)
        image_urls.append(image_path)  # Saving image paths for simplicity
    return image_urls

if __name__ == "__main__":
    prompt = sys.argv[1]  # Taking prompt from command line argument
    image_paths = generate_image(prompt)
    print(json.dumps({"image_paths": image_paths}))  # Return paths as JSON
