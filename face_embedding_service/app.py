from fastapi import FastAPI, HTTPException
from pydantic import BaseModel
from deepface import DeepFace
import numpy as np
import requests
from PIL import Image
import io
import uvicorn

app = FastAPI()

class ImageRequest(BaseModel):
    image_url: str

@app.post("/face-embedding")
async def generate_face_embedding(request: ImageRequest):
    try:
        print(f"Processing face embedding for URL: {request.image_url}")
        
        # Download image with longer timeout and retry logic
        response = requests.get(request.image_url, timeout=30, stream=True)
        response.raise_for_status()
        
        print(f"Successfully downloaded image, content length: {len(response.content)}")
        
        image = Image.open(io.BytesIO(response.content))
        if image.mode != 'RGB':
            image = image.convert('RGB')
        
        print(f"Image converted to RGB, size: {image.size}")
        
        embedding = DeepFace.represent(
            img_path=np.array(image),
            model_name='Facenet',
            enforce_detection=False
        )
        
        embedding_vector = embedding[0]['embedding'] if isinstance(embedding, list) else embedding['embedding']
        
        print(f"Successfully generated face embedding with dimension: {len(embedding_vector)}")
        
        return {
            "embedding": embedding_vector,
            "dimension": len(embedding_vector)
        }
        
    except requests.exceptions.Timeout as e:
        print(f"Timeout error downloading image: {str(e)}")
        raise HTTPException(status_code=408, detail=f"Timeout downloading image: {str(e)}")
    except requests.exceptions.RequestException as e:
        print(f"Network error downloading image: {str(e)}")
        raise HTTPException(status_code=400, detail=f"Failed to download image: {str(e)}")
    except Exception as e:
        print(f"Error generating face embedding: {str(e)}")
        raise HTTPException(status_code=500, detail=f"Failed to generate embedding: {str(e)}")

@app.get("/health")
async def health_check():
    return {"status": "healthy"}

if __name__ == "__main__":
    print("Starting Face Embedding Service on port 5001...")
    uvicorn.run(app, host="0.0.0.0", port=5001)