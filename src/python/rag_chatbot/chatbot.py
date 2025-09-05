from flask import Flask, request, jsonify, session
from flask_cors import CORS
from rag_chatbot.retriever import get_rag_answer

app = Flask(__name__)
app.secret_key = 'your_secret_key'  # Needed for session
CORS(app, supports_credentials=True)

@app.route('/ask', methods=['POST'])
def ask():
    data = request.json
    question = data.get('question', '')
    # Use session id as user_id for agentic state
    user_id = session.get('user_id')
    if not user_id:
        import uuid
        user_id = str(uuid.uuid4())
        session['user_id'] = user_id
    answer = get_rag_answer(question, user_id=user_id)
    return jsonify(answer=answer)

if __name__ == '__main__':
    app.run(port=5000)
