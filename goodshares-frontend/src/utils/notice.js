export function buildNoticeRoute(item) {
  const questionId = item.question?.id
  if (!questionId) {
    return null
  }

  const query = {}
  if (item.answer?.id) {
    query.answerId = String(item.answer.id)
  }
  if (item.comment?.id) {
    query.commentId = String(item.comment.id)
  }
  if (item.id) {
    query.noticeId = String(item.id)
  }

  return {
    path: `/question/detail/${questionId}`,
    query
  }
}
