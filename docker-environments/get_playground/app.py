from flask import Flask, request, render_template
import json

app = Flask(__name__)

@app.route('/', methods=['GET'])
def index():
    request_info = {
        'headers': dict(request.headers),
        'args': dict(request.args),
        'endpoint': request.endpoint,
        'method': request.method,
        'remote_addr': request.remote_addr,
        'path': request.path,
        'full_path': request.full_path,
        'base_url': request.base_url,
        'url': request.url,
        'user_agent': str(request.user_agent)
    }
    
    return render_template('index.html', request_info=request_info)

if __name__ == '__main__':
    app.run(host='0.0.0.0', port=5001)