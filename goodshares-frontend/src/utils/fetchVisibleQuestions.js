import { getAllQuestions } from '../api/question'

export async function fetchVisibleQuestions(isTeacher, maxPages = 100) {
  const questions = []

  let page = 1
  while (page <= maxPages) {
    const res = await getAllQuestions(page)
    const data = res.data || {}
    const list = data.list || []

    if (list.length === 0) break

    questions.push(...list)

    const totalPages = Number(data.pages || 1)
    if (page >= totalPages) break
    page += 1
  }

  return questions
}
