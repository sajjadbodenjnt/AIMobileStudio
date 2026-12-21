import http from "node:http";
import { randomBytes, scryptSync, createCipheriv, createDecipheriv, timingSafeEqual } from "node:crypto";
import { execFile } from "node:child_process";
import { promisify } from "node:util";
import { readFile } from "node:fs/promises";
import { resolve, dirname } from "node:path";
import { fileURLToPath } from "node:url";
import { createChatGPT, CHATGPT_USAGE_URL } from "@siwc/local";

const execFileAsync = promisify(execFile);
const here = dirname(fileURLToPath(import.meta.url));
const PORT = Number(process.env.AIMOBILESTUDIO_PORT || 8765);
const HOST = "127.0.0.1";
const passphrase = process.env.AIMOBILESTUDIO_VAULT_PASSWORD;
const bridgeToken = process.env.AIMOBILESTUDIO_BRIDGE_TOKEN;
if (!bridgeToken || bridgeToken.length < 32) { console.error("AIMOBILESTUDIO_BRIDGE_TOKEN must be at least 32 characters."); process.exit(1); }
if (!passphrase || passphrase.length < 12) {
  console.error("Set AIMOBILESTUDIO_VAULT_PASSWORD to a private passphrase of at least 12 characters.");
  process.exit(1);
}
const encryption = {
  id: "aimobilestudio-scrypt-aes-256-gcm-v1",
  isAvailable: () => true,
  encrypt(plaintext) {
    const salt = randomBytes(16), iv = randomBytes(12);
    const key = scryptSync(passphrase, salt, 32);
    const cipher = createCipheriv("aes-256-gcm", key, iv);
    const ciphertext = Buffer.concat([cipher.update(plaintext, "utf8"), cipher.final()]);
    return Buffer.concat([Buffer.from("ASX1"), salt, iv, cipher.getAuthTag(), ciphertext]);
  },
  decrypt(payload) {
    const data = Buffer.from(payload);
    if (data.length < 48 || data.subarray(0,4).toString() !== "ASX1") throw new Error("Invalid encrypted credential record");
    const salt=data.subarray(4,20), iv=data.subarray(20,32), tag=data.subarray(32,48), ciphertext=data.subarray(48);
    const key=scryptSync(passphrase,salt,32);
    const decipher=createDecipheriv("aes-256-gcm",key,iv);
    decipher.setAuthTag(tag);
    return Buffer.concat([decipher.update(ciphertext),decipher.final()]).toString("utf8");
  }
};
const chatgpt = createChatGPT({
  appName: "AIMobileStudio X",
  appId: "aimobilestudio-x",
  redirectPort: 0,
  storageDir: resolve(here, "data/chatgpt"),
  credentialEncryption: encryption,
  sendHostId: true,
  openBrowser: async (url) => {
    const target = new URL(url);
    if (target.origin !== "https://auth.openai.com") throw new Error("Unexpected ChatGPT authorization destination");
    await execFileAsync("am", ["start", "-a", "android.intent.action.VIEW", "-d", target.href]);
  }
});

const mime = { ".html":"text/html; charset=utf-8", ".css":"text/css; charset=utf-8", ".js":"text/javascript; charset=utf-8" };
function authorized(req) {
  const supplied = String(req.headers.authorization || "").replace(/^Bearer\\s+/i, "");
  const a = Buffer.from(supplied), b = Buffer.from(bridgeToken);
  return a.length === b.length && timingSafeEqual(a,b);
}
function json(res, status, value) {
  res.writeHead(status, {"content-type":"application/json; charset=utf-8","cache-control":"no-store","access-control-allow-origin":"http://127.0.0.1:"+PORT,"vary":"Origin"});
  res.end(JSON.stringify(value));
}
function readBody(req) {
  return new Promise((resolveBody,reject)=>{
    let raw="", size=0;
    req.on("data",chunk=>{size+=chunk.length;if(size>1024*1024){reject(new Error("Request too large"));req.destroy();return;}raw+=chunk;});
    req.on("end",()=>{try{resolveBody(raw?JSON.parse(raw):{});}catch{reject(new Error("Invalid JSON"));}});
    req.on("error",reject);
  });
}
const server = http.createServer(async (req,res)=>{
  try {
    const url = new URL(req.url || "/", "http://"+HOST+":"+PORT);
    if (req.headers.host !== HOST+":"+PORT) return json(res,403,{error:"Host not allowed"});
    if (url.pathname.startsWith("/api/") && !authorized(req)) return json(res,401,{error:"Local bridge token is missing or invalid."});
    if (req.method==="GET" && url.pathname==="/api/session") {
      const session=await chatgpt.getSession();
      return json(res,200,{session,profiles:await chatgpt.listProfiles(),usageUrl:CHATGPT_USAGE_URL});
    }
    if (req.method==="POST" && url.pathname==="/api/signin") {
      const session=await chatgpt.signIn();
      return json(res,200,{session});
    }
    if (req.method==="POST" && url.pathname==="/api/disconnect") {
      await chatgpt.disconnect();
      return json(res,200,{session:await chatgpt.getSession()});
    }
    if (req.method==="GET" && url.pathname==="/api/models") {
      const session=await chatgpt.getSession();
      if (!session.sharing) return json(res,403,{error:"ChatGPT plan usage permission is not enabled for this connection."});
      return json(res,200,{models:await chatgpt.listModels()});
    }
    if (req.method==="POST" && url.pathname==="/api/chat") {
      const body=await readBody(req), session=await chatgpt.getSession();
      if (!session.sharing) return json(res,403,{error:"Connect ChatGPT and approve Use your ChatGPT plan first."});
      const input=String(body.prompt||"").trim();
      if (!input || input.length>30000) return json(res,400,{error:"Prompt must contain 1–30,000 characters."});
      const models=await chatgpt.listModels();
      const model=models.find(x=>x.slug===body.model)?.slug || models[0]?.slug;
      if (!model) return json(res,503,{error:"No model is available for this ChatGPT connection."});
      const result=await chatgpt.streamResponse({
        model,
        input,
        instructions:"You are AIMobileStudio X, an expert software engineer. Return ONLY valid JSON, no Markdown fences, using exactly this schema: {\"files\":[{\"path\":\"relative/path\",\"content\":\"complete file content\"}],\"notes\":\"build instructions and caveats\"}. Generate a complete, buildable project matching the user prompt. For Android Java or Kotlin include Gradle settings, app build file, manifest, source and resource files. Use relative project paths only; never use absolute paths or .. segments. Include complete file contents. Never claim a build ran unless a real build result is provided."
      });
      return json(res,200,{text:result.text,model});
    }
    if (req.method==="GET" && url.pathname==="/") {
      const html=await readFile(resolve(here,"public/index.html"));
      res.writeHead(200,{"content-type":"text/html; charset=utf-8","cache-control":"no-store"});return res.end(html);
    }
    if (req.method==="GET" && url.pathname.startsWith("/assets/")) {
      const path=url.pathname.slice(1);
      if (path.includes("..")) return json(res,400,{error:"Invalid path"});
      const file=await readFile(resolve(here,"public",path));
      res.writeHead(200,{"content-type":mime[path.slice(path.lastIndexOf("."))]||"application/octet-stream"});return res.end(file);
    }
    return json(res,404,{error:"Not found"});
  } catch(error) {
    const message=error instanceof Error?error.message:"Unexpected error";
    return json(res,500,{error:message});
  }
});
server.listen(PORT,HOST,()=>console.log("AIMobileStudio X local ChatGPT bridge: http://"+HOST+":"+PORT));
process.on("SIGINT",()=>{chatgpt.cancelSignIn();server.close(()=>process.exit(0));});
