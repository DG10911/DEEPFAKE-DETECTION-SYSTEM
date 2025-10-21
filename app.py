from flask import Flask, request, jsonify
import os
from datetime import datetime
import tensorflow as tf
import numpy as np
from PIL import Image
import traceback

# Create Flask app
app = Flask(__name__)

# Folder to store uploaded images
UPLOAD_FOLDER = os.path.join(os.getcwd(), "uploads")
os.makedirs(UPLOAD_FOLDER, exist_ok=True)

# Load trained model
MODEL_PATH = os.path.join(os.getcwd(), "models", "srm_model_new_tensorflow_lates.h5")

print("[INFO] Loading SRM model...")
try:
    model = tf.keras.models.load_model(MODEL_PATH, compile=False)
    print("[INFO] Model loaded successfully!")
    print(f"[INFO] Model input shape: {model.input_shape}")
except Exception as e:
    print("[ERROR] Could not load model:", e)
    raise

# ------------------------------------------
# Routes
# ------------------------------------------
@app.route('/')
def home():
    return " Flask Deepfake Detection API is running with SRM Model!"

@app.route('/analyze', methods=['POST'])
def analyze():
    # Check if image received
    if 'image' not in request.files:
        return jsonify({"error": "No image file received"}), 400

    file = request.files['image']
    if file.filename == '':
        return jsonify({"error": "Empty filename"}), 400

    # Save uploaded image
    file_path = os.path.join(UPLOAD_FOLDER, file.filename)
    file.save(file_path)

    # ------------------------------------------
    # Process image using SRM model
    # ------------------------------------------
    try:
        # Automatically detect correct input size from model
        input_shape = model.input_shape[1:3]  # (height, width)
        print(f"[INFO] Using input size: {input_shape}")

        # Load and resize image accordingly
        img = Image.open(file_path).convert('RGB').resize(input_shape)

        # Convert to array and normalize
        img_array = np.expand_dims(np.array(img) / 255.0, axis=0)

        # Run prediction
        prediction = model.predict(img_array)[0][0]

        # Determine label and confidence
        result_label = "Fake" if prediction > 0.5 else "Real"
        confidence = float(prediction if prediction > 0.5 else 1 - prediction)

        # Prepare result
        result = {
            "file": file.filename,
            "prediction": result_label,
            "confidence": confidence,
            "timestamp": datetime.now().strftime("%Y-%m-%d %H:%M:%S")
        }

        print(f"[INFO] Processed {file.filename}: {result_label} ({confidence:.2f})")
        return jsonify(result)

    except Exception as e:
        print(f"[ERROR] Failed to analyze {file.filename}: {e}")
        traceback.print_exc()
        return jsonify({"error": "Internal server error", "details": str(e)}), 500


# ------------------------------------------
# Start Flask server
# ------------------------------------------
if __name__ == '__main__':
    app.run(debug=True, host="127.0.0.1", port=5000)
