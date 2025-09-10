from fastapi import FastAPI
from pydantic import BaseModel
from sentence_transformers import SentenceTransformer
import numpy as np

# Load multilingual embedding model
# DistilUSE: lightweight & multilingual (512 dims)
model = SentenceTransformer("sentence-transformers/distiluse-base-multilingual-cased-v2")

app = FastAPI()

class TextRequest(BaseModel):
    text: str

class TextsRequest(BaseModel):
    texts: list[str]

@app.post("/embed")
def embed_text(req: TextRequest):
    embedding = model.encode(req.text).tolist()
    return {"embedding": embedding}

@app.post("/embed-batch")
def embed_texts(req: TextsRequest):
    embeddings = model.encode(req.texts).tolist()
    return {"embeddings": embeddings}
