# rag_chatbot/retriever.py

from sentence_transformers import SentenceTransformer
from sklearn.metrics.pairwise import cosine_similarity
import numpy as np
from .context_data import CONTEXT
import os
from azure.ai.inference import ChatCompletionsClient
from azure.ai.inference.models import SystemMessage, UserMessage
from azure.core.credentials import AzureKeyCredential

# Load a small, free sentence transformer model
MODEL = SentenceTransformer('all-MiniLM-L6-v2')
CONTEXT_EMBEDDINGS = MODEL.encode(CONTEXT)

AZURE_ENDPOINT = "https://models.github.ai/inference"
AZURE_MODEL = "deepseek/DeepSeek-V3-0324"
AZURE_TOKEN = "#add you Git PAT here"

client = ChatCompletionsClient(
    endpoint=AZURE_ENDPOINT,
    credential=AzureKeyCredential(AZURE_TOKEN),
)

# In-memory user state for agentic workflow (for demo; use persistent store for production)
user_states = {}

# Define agentic workflows and required fields
AGENTIC_TASKS = {
    'set_ride_alert': ['from_location', 'to_location', 'date'],
    'create_ride': ['origin', 'destination', 'via_route', 'seats', 'vehicle_details', 'date', 'time', 'cost'],
    'book_ride': ['ride_id', 'seats_requested', 'pickup_location', 'drop_location'],
    'chat': ['recipient', 'message'],
    'login': ['username', 'password'],
    'signup': ['username', 'email', 'full_name', 'phone_number', 'role', 'password'],
    # Add more as needed
}

# Helper to detect intent/task from question
# (In production, use LLM or intent classifier)
def detect_task(question):
    q = question.lower()
    # More robust intent detection
    if any(kw in q for kw in ['set ride alert', 'ride alert', 'alert for ride']):
        return 'set_ride_alert'
    if any(kw in q for kw in ['create ride', 'offer ride', 'add ride']):
        return 'create_ride'
    if any(kw in q for kw in ['book ride', 'reserve ride', 'join ride']):
        return 'book_ride'
    if any(kw in q for kw in ['chat with', 'send message', 'message user', 'contact']):
        return 'chat'
    if any(kw in q for kw in ['login', 'log in', 'sign in']):
        return 'login'
    if any(kw in q for kw in ['sign up', 'signup', 'register', 'create account']):
        return 'signup'
    return None

def get_rag_answer(question, user_id=None):
    # Always check for agentic task first
    task = detect_task(question)
    if user_id is not None:
        state = user_states.get(user_id, {})
        # If in the middle of a task, continue collecting info
        if 'pending_task' in state:
            task = state['pending_task']
            required_fields = AGENTIC_TASKS[task]
            for field in required_fields:
                if field not in state:
                    state[field] = question
                    user_states[user_id] = state
                    # Ask for next missing field
                    next_fields = [f for f in required_fields if f not in state]
                    if next_fields:
                        pretty = next_fields[0].replace('_', ' ').capitalize()
                        return f"What is the {pretty}?"
                    # All fields collected, ask for confirmation
                    summary = ', '.join(f"{f.replace('_',' ')}: {state[f]}" for f in required_fields)
                    return f"You want to {task.replace('_',' ')} with {summary}. Should I proceed? (yes/no)"
            # Wait for confirmation
            if 'confirmation' not in state:
                if question.strip().lower() in ['yes', 'y']:
                    user_states.pop(user_id, None)
                    return f"Your request to {task.replace('_',' ')} has been completed!"
                else:
                    user_states.pop(user_id, None)
                    return f"{task.replace('_',' ').capitalize()} cancelled."
        # Detect new agentic task
        if task:
            user_states[user_id] = {'pending_task': task}
            pretty = AGENTIC_TASKS[task][0].replace('_', ' ').capitalize()
            return f"Let's {task.replace('_',' ')}! What is the {pretty}?"
    # Only use RAG/LLM for general questions (not agentic tasks)
    if task:
        # If user is not in a session, start agentic workflow
        return "Let's start with some details. What is the first required information?"
    # Embed the question
    question_embedding = MODEL.encode([question])[0]
    # Compute similarity with context
    similarities = cosine_similarity([question_embedding], CONTEXT_EMBEDDINGS)[0]
    # Get the most relevant context
    best_idx = int(np.argmax(similarities))
    best_context = CONTEXT[best_idx]
    # Use the best context as system prompt for the LLM
    try:
        response = client.complete(
            messages=[
                SystemMessage(best_context),
                UserMessage(question),
            ],
            temperature=0.7,
            top_p=0.9,
            max_tokens=512,
            model=AZURE_MODEL
        )
        return response.choices[0].message.content
    except Exception as e:
        return f"Sorry, I couldn't process your request right now. (Error: {e})\nContext: {best_context}"
