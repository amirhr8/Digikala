package ir.truelearn.digikala.feature.product

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.truelearn.digikala.data.model.product_detail.NewComment
import ir.truelearn.digikala.data.remote.NetworkResult
import ir.truelearn.digikala.data.remote.FailureKind
import ir.truelearn.digikala.data.source.ProductCommentsDataSource
import ir.truelearn.digikala.data.source.UserCommentsDataSource
import ir.truelearn.digikala.repository.CommentRepository
import ir.truelearn.digikala.core.session.SessionStore
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class CommentViewModel @Inject constructor(private val repository: CommentRepository, private val session: SessionStore) : ViewModel() {
    private data class Query(val product: Boolean, val key: String)

    private val query = MutableStateFlow<Query?>(null)
    val comments = query.flatMapLatest { request ->
        if (request == null || request.key.isBlank()) flowOf(PagingData.empty())
        else Pager(PagingConfig(pageSize = 5)) {
            if (request.product) ProductCommentsDataSource(repository, request.key)
            else UserCommentsDataSource(repository, request.key)
        }.flow
    }.cachedIn(viewModelScope)

    private val _newCommentResult = MutableStateFlow<NetworkResult<String>>(NetworkResult.Loading())
    val newCommentResult = _newCommentResult.asStateFlow()
    private val _submitting = MutableStateFlow(false)
    val submitting = _submitting.asStateFlow()
    private var submission: Job? = null

    fun setNewComment(newComment: NewComment) {
        if (submission?.isActive == true || !_submitting.compareAndSet(false, true)) return
        _newCommentResult.value = NetworkResult.Loading()
        submission = viewModelScope.launch {
            try {
                val result = repository.setNewComment(newComment)
                _newCommentResult.value = if (result is NetworkResult.Success && result.message != "کامنت با موفقیت ثبت شد") {
                    NetworkResult.Error("Review was not accepted", kind = FailureKind.BusinessRule)
                } else result
            } finally {
                _submitting.value = false
            }
        }
    }

    fun selectComments(product: Boolean, productId: String) {
        query.value = Query(product, if (product) productId else session.state.value.token.orEmpty())
    }
}
