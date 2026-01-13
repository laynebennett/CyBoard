var chatWebSocket;

function connect() {
    var userName = document.getElementById("username").value;
    var serverAddress = document.getElementById("wsserver").value;
    var fullUrl = serverAddress + userName;
    //var url = "ws://echo.websocket.org";

    chatWebSocket = new WebSocket(fullUrl);

    chatWebSocket.onmessage = function(event) { // Called when client receives a message from the server
        console.log(event.data);

        // display on browser
        var chatLog = document.getElementById("log");
        chatLog.innerHTML += "message from server: " + event.data + "\n";
    };

    chatWebSocket.onopen = function(event) { // called when connection is opened
        var chatLog = document.getElementById("log");
        chatLog.innerHTML += "Connected to " + event.currentTarget.url + "\n";
    };
}

function send() {  // this is how to send messages
    var messageContent = document.getElementById("msg").value;
    chatWebSocket.send(messageContent);
    document.getElementById("msg").value = "";
}

function addEmoji(emoji) {
    var messageInput = document.getElementById("msg");
    messageInput.value += emoji;
}
