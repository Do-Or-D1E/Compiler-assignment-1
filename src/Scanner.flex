/* -------------------------------------------------------------------------
   CS4031 Compiler Construction - Assignment 01
   JFlex Specification for Custom Language Scanner
   ------------------------------------------------------------------------- */

import java.io.*;

%%

/* --- User Code Section --- */
%class Yylex
%public
%unicode
%line
%column
%type Token

%{
  // Helper method to create tokens with correct line/col
  private Token token(TokenType type) {
      // yyline and yycolumn are 0-indexed in JFlex, so we add 1
      return new Token(type, yytext(), yyline + 1, yycolumn + 1);
  }

  // Helper for error reporting
  private void error(String message) {
      System.err.println("Error at line " + (yyline+1) + ", col " + (yycolumn+1) + ": " + message);
  }
%}

/* --- Macro Definitions --- */

LineTerminator = \r|\n|\r\n
WhiteSpace     = {LineTerminator} | [ \t\f]

Digit          = [0-9]

// 3.3 Integer Literals: [+-]?[0-9]+
IntegerLiteral = [+-]? {Digit}+

// 3.4 Floating-Point Literals
// Pattern: [+-]?[0-9]+\.[0-9]{1,6} ([eE] [+]?[0-9]+)?
FloatLiteral   = [+-]? {Digit}+ \. {Digit}{1,6} ([eE] [+-]? {Digit}+)?

// 3.2 Identifiers
// Must start with Uppercase, followed by a-z, 0-9, or _. Max length 31 check handled in action code if strict.
Identifier     = [A-Z] [a-z0-9_]*

// 3.5 String Literals
// Regex: "([^"\\\n]|\\.)*"
StringLiteral  = \" ( [^\"\\\n] | \\. )* \"

// 3.6 Character Literals
// Regex: '([^'\\\n]|\\.)'
CharLiteral    = \' ( [^'\\\n] | \\. ) \'

// 3.10 Comments
SingleLineComment = "##" [^\r\n]*
MultiLineComment  = "#|" ~"|#"

%%

/* --- Lexical Rules (Priority Order based on Section 3.12) --- */

/* 1. Comments (Highest Priority) */
{MultiLineComment}   { /* Ignore */ }
{SingleLineComment}  { /* Ignore */ }

/* 2. Whitespace */
{WhiteSpace}         { /* Ignore */ }

/* 3. Keywords (Case-Sensitive) */
"start"              { return token(TokenType.KEYWORD); }
"finish"             { return token(TokenType.KEYWORD); }
"loop"               { return token(TokenType.KEYWORD); }
"condition"          { return token(TokenType.KEYWORD); }
"declare"            { return token(TokenType.KEYWORD); }
"output"             { return token(TokenType.KEYWORD); }
"input"              { return token(TokenType.KEYWORD); }
"function"           { return token(TokenType.KEYWORD); }
"return"             { return token(TokenType.KEYWORD); }
"break"              { return token(TokenType.KEYWORD); }
"continue"           { return token(TokenType.KEYWORD); }
"else"               { return token(TokenType.KEYWORD); }
"if"                 { return token(TokenType.KEYWORD); }

/* 4. Boolean Literals */
"true"               { return token(TokenType.BOOLEAN_LITERAL); }
"false"              { return token(TokenType.BOOLEAN_LITERAL); }

/* 5. Operators (Multi-char first for longest match) */
"=="                 { return token(TokenType.OPERATOR); }
"!="                 { return token(TokenType.OPERATOR); }
"<="                 { return token(TokenType.OPERATOR); }
">="                 { return token(TokenType.OPERATOR); }
"&&"                 { return token(TokenType.OPERATOR); }
"||"                 { return token(TokenType.OPERATOR); }
"++"                 { return token(TokenType.OPERATOR); }
"--"                 { return token(TokenType.OPERATOR); }
"+="                 { return token(TokenType.OPERATOR); }
"-="                 { return token(TokenType.OPERATOR); }
"*="                 { return token(TokenType.OPERATOR); }
"/="                 { return token(TokenType.OPERATOR); }
"**"                 { return token(TokenType.OPERATOR); }

/* 6. Operators (Single-char) */
"+"                  { return token(TokenType.OPERATOR); }
"-"                  { return token(TokenType.OPERATOR); }
"*"                  { return token(TokenType.OPERATOR); }
"/"                  { return token(TokenType.OPERATOR); }
"%"                  { return token(TokenType.OPERATOR); }
"<"                  { return token(TokenType.OPERATOR); }
">"                  { return token(TokenType.OPERATOR); }
"!"                  { return token(TokenType.OPERATOR); }
"="                  { return token(TokenType.OPERATOR); }

/* 7. Punctuators */
"("                  { return token(TokenType.PUNCTUATOR); }
")"                  { return token(TokenType.PUNCTUATOR); }
"{"                  { return token(TokenType.PUNCTUATOR); }
"}"                  { return token(TokenType.PUNCTUATOR); }
"["                  { return token(TokenType.PUNCTUATOR); }
"]"                  { return token(TokenType.PUNCTUATOR); }
","                  { return token(TokenType.PUNCTUATOR); }
";"                  { return token(TokenType.PUNCTUATOR); }
":"                  { return token(TokenType.PUNCTUATOR); }

/* 8. Literals (Specific types) */
{FloatLiteral}       { return token(TokenType.FLOAT_LITERAL); }
{IntegerLiteral}     { return token(TokenType.INTEGER_LITERAL); }
{StringLiteral}      { return token(TokenType.STRING_LITERAL); }
{CharLiteral}        { return token(TokenType.CHAR_LITERAL); }

/* 9. Identifiers (Lowest priority among patterns) */
{Identifier}         { return token(TokenType.IDENTIFIER); }

/* 10. Error Fallback */
.                    { error("Illegal character <" + yytext() + ">"); }