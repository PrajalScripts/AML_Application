from fastapi import FastAPI, HTTPException
from pydantic import BaseModel
from sentence_transformers import SentenceTransformer
import uvicorn
from sklearn.metrics.pairwise import cosine_similarity
from deep_translator import GoogleTranslator
import logging

model = SentenceTransformer("sentence-transformers/all-MiniLM-L6-v2")
app = FastAPI()

logging.basicConfig(level=logging.INFO)

class TextRequest(BaseModel):
    text: str

class TextsRequest(BaseModel):
    texts: list[str]



@app.get("/health")
def health_check():
    return {"status": "healthy"}

def is_english(text):
    """Check if text is primarily English"""
    if not text:
        return True
    # Simple heuristic: if >70% characters are ASCII letters/spaces/punctuation
    ascii_chars = sum(1 for c in text if ord(c) < 128)
    return (ascii_chars / len(text)) > 0.7

def translate_to_english(text):
    """Translate text to English if not already English"""
    try:
        # Skip translation if already English
        if is_english(text):
            return text.lower()
            
        # Auto-detect and translate to English
        translated = GoogleTranslator(source='auto', target='en').translate(text)
        logging.info(f"Translated '{text}' -> '{translated}'")
        return translated.lower()
    except Exception as e:
        logging.warning(f"Translation failed for '{text}': {e}")
        return text.lower()  # Return original in lowercase if translation fails

@app.post("/embed")
def embed_text(req: TextRequest):
    try:
        # Translate to English before embedding (already lowercase)
        english_text = translate_to_english(req.text.strip())
        embedding = model.encode(english_text).tolist()
        return {"embedding": embedding}
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))

@app.post("/embed-batch")
def embed_texts(req: TextsRequest):
    try:
        # Translate all texts to English before embedding (already lowercase)
        english_texts = [translate_to_english(text.strip()) for text in req.texts]
        embeddings = model.encode(english_texts).tolist()
        return {"embeddings": embeddings}
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))





if __name__ == "__main__":
    uvicorn.run(app, host="0.0.0.0", port=8000)
