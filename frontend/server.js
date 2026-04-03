const https = require('https');
const fs = require('fs');
const path = require('path');
const express = require('express');
const app = express();
const PORT = 8081;
const { createProxyMiddleware } = require('http-proxy-middleware');

// Read the certificate and key
const options = {
    key: fs.readFileSync(path.join(__dirname, 'server.key')),
    cert: fs.readFileSync(path.join(__dirname, 'server.crt'))
};

// Serve static files from the current directory (or change it to your build folder)
app.use(express.static(path.join(__dirname)));

// Proxy the API requests to the backend server
app.use('/api', createProxyMiddleware({ target: 'http://localhost:8080', changeOrigin: true,
    pathRewrite: {
        '^/api': ''
    },
    secure: false,
}));

// Serve the frontend pages
app.get('/:page', (req, res) => {
    const filePath = path.join(__dirname, `${req.params.page}.html`);
    res.sendFile(filePath, (err) => {
        if (err) {
            res.status(404).send('Page not found');
        }
    });
});

// Serve the index page
app.get('/', (req, res) => {
    res.sendFile(path.join(__dirname, 'index.html'));
});

// Start the server
https.createServer(options, app).listen(PORT, () => {
    console.log(`HTTPS server is running at https://localhost:${PORT}`);
});
