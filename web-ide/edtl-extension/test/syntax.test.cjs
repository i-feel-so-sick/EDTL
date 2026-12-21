'use strict';

const assert = require('node:assert/strict');
const test = require('node:test');
const grammar = require('../syntaxes/edtl.tmLanguage.json');
const configuration = require('../language-configuration.json');

function matches(scope, source) {
    return grammar.patterns
        .filter(pattern => pattern.name === scope && pattern.match)
        .some(pattern => new RegExp(pattern.match).test(source));
}

test('all EDTL requirement attributes and declaration keywords are highlighted', () => {
    const keywords = [
        'ABBR', 'END_ABBR', 'MACROS', 'END_MACROS',
        'REQ', 'TRIGGER', 'INVARIANT', 'FINAL', 'DELAY', 'REACTION', 'RELEASE', 'END_REQ',
        'VAR_INPUT', 'VAR_OUTPUT', 'VAR_INIT', 'END_VAR', 'INTERVAL',
        'INPUT_PORTS_COUNTER', 'OUTPUT_PORTS_COUNTER', 'AT', 'NL:'
    ];

    for (const keyword of keywords) {
        assert.ok(matches('keyword.other.edtl', keyword), keyword);
    }

    assert.ok(!matches('keyword.other.edtl', 'TRIGGERED'));
    assert.ok(!matches('keyword.other.edtl', 'NL'));
});

test('symbolic and word operators are both highlighted', () => {
    for (const operator of [':=', '=', '==', '<>', '<=', '>=', '+', '-', '*', '/', '&&', '||', '!',
        'AND', 'OR', 'XOR', 'NOT', 'FE', 'RE', 'HIGH', 'LOW', 'TAU', 'MOD']) {
        assert.ok(matches('keyword.operator.edtl', operator), operator);
    }
});

test('time, Boolean and direct-address literals use their own scopes', () => {
    assert.ok(matches('constant.numeric.time.edtl', 'T#3d_2h_10ms_2us_3ns'));
    assert.ok(matches('constant.numeric.time.edtl', 'T#500us'));
    assert.ok(matches('constant.language.boolean.edtl', 'TRUE'));
    assert.ok(matches('constant.language.boolean.edtl', 'FALSE'));
    for (const address of ['%IX0.1', '%QB7', '%MW3.2']) {
        assert.ok(matches('variable.other.direct.edtl', address), address);
    }
    assert.ok(!matches('variable.other.direct.edtl', '%IX9'));
    assert.ok(!matches('variable.other.direct.edtl', '%IX0.9'));
});

test('both EDTL block-comment forms retain their matching delimiter', () => {
    const blocks = grammar.patterns.filter(pattern => pattern.name === 'comment.block.edtl');
    assert.equal(blocks.length, 2);
    const cStyle = blocks.find(pattern => new RegExp(pattern.begin).test('/*'));
    const iecStyle = blocks.find(pattern => new RegExp(pattern.begin).test('(*'));
    assert.ok(new RegExp(cStyle.end).test('*/'));
    assert.ok(!new RegExp(cStyle.end).test('*)'));
    assert.ok(new RegExp(iecStyle.end).test('*)'));
    assert.ok(!new RegExp(iecStyle.end).test('*/'));
});

test('both supported quote styles are configured', () => {
    for (const quote of ['"', "'"]) {
        const string = grammar.patterns.find(pattern => pattern.begin === quote && pattern.end === quote);
        assert.ok(string);
        assert.ok(configuration.autoClosingPairs.some(pair => pair.open === quote && pair.close === quote));
        assert.ok(configuration.surroundingPairs.some(pair => pair[0] === quote && pair[1] === quote));
    }
});
