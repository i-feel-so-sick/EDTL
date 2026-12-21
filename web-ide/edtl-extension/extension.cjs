'use strict';

const fs = require('node:fs');
const path = require('node:path');
const vscode = require('vscode');
const { LanguageClient, TransportKind } = require('vscode-languageclient/node');

let client;

async function activate(context) {
    const jar = context.asAbsolutePath(path.join('server', 'edtl-language-server.jar'));

    if (!fs.existsSync(jar)) {
        vscode.window.showErrorMessage('EDTL language server is missing. Build the language server first.');
        return;
    }

    const executable = {
        command: process.env.EDTL_JAVA || 'java',
        args: ['-jar', jar],
        transport: TransportKind.stdio
    };

    const watcher = vscode.workspace.createFileSystemWatcher('**/*.edtl');
    context.subscriptions.push(watcher);

    client = new LanguageClient('edtl', 'EDTL Language Server', executable, {
        documentSelector: [{ scheme: 'file', language: 'edtl' }],
        synchronize: { fileEvents: watcher }
    });

    await client.start();
}

async function deactivate() {
    if (client) {
        await client.stop();
    }
}

module.exports = { activate, deactivate };
