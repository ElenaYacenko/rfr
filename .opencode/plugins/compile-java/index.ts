import { Plugin } from "@opencode/plugin"
import { spawn } from "node:child_process"
import * as fs from "node:fs"
import * as path from "node:path"

const WATCHED_TOOLS = new Set(["edit", "write", "multi_edit", "multiedit"])
const GRADLE_TIMEOUT_MS = 300_000

type AnyRecord = Record<string, unknown>

function extractFilePath(input: unknown): string | undefined {
  if (input === null || typeof input !== "object") return undefined
  const record = input as AnyRecord
  for (const key of ["path", "filePath", "file_path"]) {
    const value = record[key]
    if (typeof value === "string" && value.length > 0) return value
  }
  return undefined
}

function toPosix(p: string): string {
  return p.replaceAll("\\", "/")
}

function resolveWithin(root: string, filePath: string): string | undefined {
  const normalized = toPosix(path.posix.normalize(toPosix(filePath)))
  const normalizedRoot = toPosix(path.posix.normalize(root))
  const withSuffix = normalizedRoot.endsWith("/") ? normalizedRoot : `${normalizedRoot}/`
  if (normalized.startsWith(withSuffix)) return normalized
  if (path.posix.isAbsolute(normalized)) return undefined
  return `${withSuffix}${normalized}`
}

function findModuleDir(root: string, file: string): string | undefined {
  let dir = path.posix.dirname(file)
  while (dir !== root && dir.startsWith(`${root}/`)) {
    if (
      fs.existsSync(path.posix.join(dir, "build.gradle")) ||
      fs.existsSync(path.posix.join(dir, "build.gradle.kts"))
    ) {
      return dir
    }
    dir = path.posix.dirname(dir)
  }
  return undefined
}

function projectPath(root: string, moduleDir: string): string {
  return `:${moduleDir.slice(root.length + 1)}`
}

function runGradlew(root: string, project: string): Promise<{ code: number | null; output: string }> {
  const gradlew = process.platform === "win32" ? "gradlew.bat" : "./gradlew"
  const command = `${gradlew} ${project}:testClasses -q --console=plain`
  return new Promise((resolve) => {
    const child = spawn(command, { cwd: root, shell: true, windowsHide: true })
    let output = ""
    const append = (chunk: Buffer) => {
      output += chunk.toString("utf8")
    }
    child.stdout.on("data", append)
    child.stderr.on("data", append)
    const timer = setTimeout(() => {
      output += `\n[compile-java] gradle timed out after ${GRADLE_TIMEOUT_MS / 1000}s and was killed\n`
      child.kill("SIGKILL")
    }, GRADLE_TIMEOUT_MS)
    child.on("error", (error) => {
      clearTimeout(timer)
      resolve({ code: null, output: `spawn failed: ${error.message}\n${output}` })
    })
    child.on("close", (code) => {
      clearTimeout(timer)
      resolve({ code, output })
    })
  })
}

function lastLines(output: string, count: number): string {
  const lines = output.trim().split(/\r?\n/).filter((line) => line.length > 0)
  return lines.slice(-count).join("\n")
}

function appendToResult(result: unknown, text: string): AnyRecord {
  const base = (result === null || typeof result !== "object" ? {} : result) as AnyRecord
  const content = base.content
  if (Array.isArray(content)) {
    return { ...base, content: [...content, { type: "text", text }] }
  }
  if (typeof content === "string") {
    return { ...base, content: `${content}\n${text}` }
  }
  return { ...base, metadata: { ...(base.metadata as AnyRecord | undefined), compileJava: text } }
}

let running = false
let queued: { root: string; project: string; file: string; resolve: (text: string | undefined) => void } | undefined

async function runCompile(root: string, project: string, file: string): Promise<string | undefined> {
  const { code, output } = await runGradlew(root, project)
  if (code === 0) {
    console.log(`[compile-java] compilation of ${project} passed after editing ${file}`)
    return undefined
  }
  const message = `Compilation of ${project} failed after editing ${file}:\n${lastLines(output, 80)}`
  console.error(`[compile-java] ${message}`)
  return message
}

async function drainQueue(): Promise<void> {
  running = true
  try {
    while (queued) {
      const job = queued
      queued = undefined
      const message = await runCompile(job.root, job.project, job.file)
      job.resolve(message)
    }
  } finally {
    running = false
  }
}

function compileAsync(root: string, project: string, file: string): Promise<string | undefined> {
  return new Promise((resolve) => {
    if (queued) {
      queued.resolve(undefined)
    }
    queued = { root, project, file, resolve }
    if (!running) {
      void drainQueue()
    }
  })
}

export default Plugin.define({
  id: "compile-java",
  async setup(ctx) {
    const root = toPosix(ctx.location.directory)
    console.log(`[compile-java] loaded for ${root}`)
    await ctx.tool.hook("execute.after", async (event: AnyRecord) => {
      const tool = event.tool
      if (typeof tool !== "string" || !WATCHED_TOOLS.has(tool)) return
      if (event.status !== "completed") return
      const input = extractFilePath(event.input)
      if (!input) return
      const file = resolveWithin(root, input)
      if (!file || !file.endsWith(".java")) return
      const moduleDir = findModuleDir(root, file)
      if (!moduleDir) return
      const project = projectPath(root, moduleDir)
      const message = await compileAsync(root, project, file)
      if (message) {
        event.result = appendToResult(event.result, message)
      }
    })
  },
})
