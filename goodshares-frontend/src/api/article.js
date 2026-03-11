import request from '../utils/request'

export function getArticles(pageNum = 1, pageSize = 12) {
    return request.get('/articles', { params: { pageNum, pageSize } })
}

export function getArticleDetail(id) {
    return request.get(`/articles/${id}`)
}

export function publishArticle(data) {
    return request.post('/articles', data)
}

export function deleteArticle(id) {
    return request.delete(`/articles/${id}`)
}

export function getArticleComments(articleId) {
    return request.get(`/articles/${articleId}/comments`)
}

export function addArticleComment(articleId, content) {
    const params = new URLSearchParams()
    params.append('articleId', articleId)
    params.append('content', content)
    return request.post(`/articles/${articleId}/comments`, params)
}

export function getArticlesByUserId(userId, pageNum = 1, pageSize = 10) {
    return request.get(`/articles/user/${userId}`, { params: { pageNum, pageSize } })
}
