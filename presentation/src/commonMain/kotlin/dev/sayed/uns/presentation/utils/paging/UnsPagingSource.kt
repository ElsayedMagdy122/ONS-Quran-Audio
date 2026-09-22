package dev.sayed.uns.presentation.utils.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState

/**
 * A reusable, generic [PagingSource] implementation for presentation layer pagination in UNS app.
 *
 * @param T The domain/data type being paginated.
 * @param fetchData A suspend function taking page index (1-based) and loadSize, returning a List of items.
 * @param onPageLoaded Optional callback invoked after successfully loading a page.
 */
class UnsPagingSource<T : Any>(
    private val fetchData: suspend (page: Int, pageSize: Int) -> List<T>,
    private val onPageLoaded: (suspend (page: Int, items: List<T>) -> Unit)? = null
) : PagingSource<Int, T>() {

    override fun getRefreshKey(state: PagingState<Int, T>): Int? {
        return state.anchorPosition?.let { anchorPosition ->
            val anchorPage = state.closestPageToPosition(anchorPosition)
            anchorPage?.prevKey?.plus(1) ?: anchorPage?.nextKey?.minus(1)
        }
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, T> {
        val page = params.key ?: 1
        val pageSize = params.loadSize

        return try {
            val items = fetchData(page, pageSize)

            if (items.isNotEmpty()) {
                onPageLoaded?.invoke(page, items)
            }

            LoadResult.Page(
                data = items,
                prevKey = if (page == 1) null else page - 1,
                nextKey = if (items.isEmpty() || items.size < pageSize) null else page + 1
            )
        } catch (t: Throwable) {
            LoadResult.Error(t)
        }
    }
}
