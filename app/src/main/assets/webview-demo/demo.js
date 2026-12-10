const counter = document.getElementById("counter");
const closeButton = document.getElementById("close");
let count = 0;

document.getElementById("increment").addEventListener("click", () => {
    count += 1;
    counter.textContent = String(count);
});

const bridge = window.HandsonAndroid;
if (bridge && typeof bridge.postMessage === "function") {
    closeButton.disabled = false;
    closeButton.addEventListener("click", () => {
        bridge.postMessage(JSON.stringify({ action: "closeWebView" }));
    });
} else {
    document.getElementById("bridge-unavailable").hidden = false;
}
