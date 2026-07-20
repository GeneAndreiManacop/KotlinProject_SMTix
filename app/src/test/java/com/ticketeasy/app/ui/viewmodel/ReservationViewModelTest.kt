package com.ticketeasy.app.ui.viewmodel

import com.ticketeasy.app.data.model.Movie
import com.ticketeasy.app.data.model.MovieStatus
import com.ticketeasy.app.data.model.PaymentMethod
import com.ticketeasy.app.data.model.ReservationDraft
import com.ticketeasy.app.data.model.Showtime
import com.ticketeasy.app.data.repository.ReservationRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.*

@OptIn(ExperimentalCoroutinesApi::class)
class ReservationViewModelTest {

    private fun <T> anyObject(): T {
        return any()
    }

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var repository: ReservationRepository
    private lateinit var viewModel: ReservationViewModel

    private val testMovie = Movie(
        movieKey = "moana",
        title = "Moana",
        year = "2016",
        rated = "PG",
        runtime = "107 min",
        genres = listOf("Animation"),
        plot = "Plot",
        status = MovieStatus.NOW_SHOWING,
        cinemaNumbers = listOf(1),
        posterResId = null,
        ticketPrice = 350.0,
        schedules = listOf(
            Showtime("s1", "moana", 1, "2026-07-20", "13:00", 350.0)
        )
    )

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        repository = mock(ReservationRepository::class.java)
        viewModel = ReservationViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loadReservationData success generates layout and fetches reserved seats`() = runTest {
        val movieKey = "moana"
        val showtimeId = "s1"
        val reserved = listOf("A1", "A2")
        
        `when`(repository.getMovieByKey(movieKey)).thenReturn(testMovie)
        `when`(repository.getShowtimeById(testMovie, showtimeId)).thenReturn(testMovie.schedules.first())
        `when`(repository.getReservedSeats(movieKey, 1, "2026-07-20", "13:00")).thenReturn(reserved)

        viewModel.loadReservationData(movieKey, showtimeId, 1L)
        
        val state = viewModel.uiState.value
        assertEquals(30, state.seatLayout.size) // 5 rows * 6 seats
        assertEquals(setOf("A1", "A2"), state.unavailableSeats)
        assertTrue(state.selectedSeats.isEmpty())
        assertNull(state.error)
    }

    @Test
    fun `toggleSeatSelection adds available seat`() = runTest {
        `when`(repository.getMovieByKey("moana")).thenReturn(testMovie)
        `when`(repository.getShowtimeById(testMovie, "s1")).thenReturn(testMovie.schedules.first())
        `when`(repository.getReservedSeats(anyString(), anyInt(), anyString(), anyString())).thenReturn(emptyList())

        viewModel.loadReservationData("moana", "s1", 1L)
        viewModel.toggleSeatSelection("B1")
        
        val state = viewModel.uiState.value
        assertEquals(setOf("B1"), state.selectedSeats)
        assertEquals(350.0, state.totalAmount, 0.0)
        assertTrue(state.canContinue)
    }

    @Test
    fun `toggleSeatSelection removes selected seat`() = runTest {
        `when`(repository.getMovieByKey("moana")).thenReturn(testMovie)
        `when`(repository.getShowtimeById(testMovie, "s1")).thenReturn(testMovie.schedules.first())
        `when`(repository.getReservedSeats(anyString(), anyInt(), anyString(), anyString())).thenReturn(emptyList())

        viewModel.loadReservationData("moana", "s1", 1L)
        viewModel.toggleSeatSelection("B1")
        viewModel.toggleSeatSelection("B1")
        
        val state = viewModel.uiState.value
        assertTrue(state.selectedSeats.isEmpty())
        assertFalse(state.canContinue)
    }

    @Test
    fun `toggleSeatSelection ignores unavailable seat`() = runTest {
        `when`(repository.getMovieByKey("moana")).thenReturn(testMovie)
        `when`(repository.getShowtimeById(testMovie, "s1")).thenReturn(testMovie.schedules.first())
        `when`(repository.getReservedSeats(anyString(), anyInt(), anyString(), anyString())).thenReturn(listOf("A1"))

        viewModel.loadReservationData("moana", "s1", 1L)
        viewModel.toggleSeatSelection("A1")
        
        val state = viewModel.uiState.value
        assertTrue(state.selectedSeats.isEmpty())
    }

    @Test
    fun `toggleSeatSelection respects max limit`() = runTest {
        `when`(repository.getMovieByKey("moana")).thenReturn(testMovie)
        `when`(repository.getShowtimeById(testMovie, "s1")).thenReturn(testMovie.schedules.first())
        `when`(repository.getReservedSeats(anyString(), anyInt(), anyString(), anyString())).thenReturn(emptyList())

        viewModel.loadReservationData("moana", "s1", 1L)
        listOf("A1", "A2", "A3", "A4", "A5", "A6").forEach { viewModel.toggleSeatSelection(it) }
        
        viewModel.toggleSeatSelection("B1")
        
        val state = viewModel.uiState.value
        assertEquals(6, state.selectedSeats.size)
        assertEquals("You can select up to 6 seats.", state.infoMessage)
    }

    @Test
    fun `prepareSummary rechecks availability and removes newly unavailable seats`() = runTest {
        `when`(repository.getMovieByKey("moana")).thenReturn(testMovie)
        `when`(repository.getShowtimeById(testMovie, "s1")).thenReturn(testMovie.schedules.first())
        `when`(repository.getReservedSeats(anyString(), anyInt(), anyString(), anyString())).thenReturn(emptyList())

        viewModel.loadReservationData("moana", "s1", 1L)
        viewModel.toggleSeatSelection("A1")
        
        // Simulate A1 becoming reserved in the background
        `when`(repository.getReservedSeats(anyString(), anyInt(), anyString(), anyString())).thenReturn(listOf("A1"))
        
        val success = viewModel.prepareSummary(1L)
        
        assertFalse(success)
        val state = viewModel.uiState.value
        assertTrue(state.selectedSeats.isEmpty())
        assertEquals("Some selected seats just became unavailable.", state.infoMessage)
    }

    @Test
    fun `prepareSummary success creates draft`() = runTest {
        `when`(repository.getMovieByKey("moana")).thenReturn(testMovie)
        `when`(repository.getShowtimeById(testMovie, "s1")).thenReturn(testMovie.schedules.first())
        `when`(repository.getReservedSeats(anyString(), anyInt(), anyString(), anyString())).thenReturn(emptyList())

        viewModel.loadReservationData("moana", "s1", 1L)
        viewModel.toggleSeatSelection("A1")
        
        val success = viewModel.prepareSummary(1L)
        
        assertTrue(success)
        val draft = viewModel.uiState.value.draft
        assertNotNull(draft)
        assertEquals(listOf("A1"), draft?.selectedSeats)
        assertEquals(350.0, draft?.totalAmount ?: 0.0, 0.0)
    }

    @Test
    fun `confirmSimulatedPayment success updates confirmedTicketId`() = runTest {
        `when`(repository.getMovieByKey("moana")).thenReturn(testMovie)
        `when`(repository.getShowtimeById(testMovie, "s1")).thenReturn(testMovie.schedules.first())
        `when`(repository.getReservedSeats(anyString(), anyInt(), anyString(), anyString())).thenReturn(emptyList())

        viewModel.loadReservationData("moana", "s1", 1L)
        viewModel.toggleSeatSelection("A1")
        viewModel.prepareSummary(1L)
        
        viewModel.selectPaymentMethod(PaymentMethod.GCASH)
        
        val ticketId = "TCKEY-20260720-0001"
        `when`(repository.confirmReservation(anyObject(), anyString())).thenReturn(ticketId)
        
        viewModel.confirmSimulatedPayment()
        testDispatcher.scheduler.advanceUntilIdle()
        
        val state = viewModel.uiState.value
        assertEquals(ticketId, state.confirmedTicketId)
        assertTrue(state.selectedSeats.isEmpty())
        assertFalse(state.isConfirming)
    }

    @Test
    fun `confirmSimulatedPayment failure sets error`() = runTest {
        `when`(repository.getMovieByKey("moana")).thenReturn(testMovie)
        `when`(repository.getShowtimeById(testMovie, "s1")).thenReturn(testMovie.schedules.first())
        `when`(repository.getReservedSeats(anyString(), anyInt(), anyString(), anyString())).thenReturn(emptyList())

        viewModel.loadReservationData("moana", "s1", 1L)
        viewModel.toggleSeatSelection("A1")
        viewModel.prepareSummary(1L)
        
        viewModel.selectPaymentMethod(PaymentMethod.GCASH)
        
        `when`(repository.confirmReservation(anyObject(), anyString())).thenReturn(null)
        
        viewModel.confirmSimulatedPayment()
        testDispatcher.scheduler.advanceUntilIdle()
        
        val state = viewModel.uiState.value
        assertNull(state.confirmedTicketId)
        assertNotNull(state.error)
        assertFalse(state.isConfirming)
    }

    @Test
    fun `loadTicketDetails success updates state`() = runTest {
        val ticketId = "TCKEY-1"
        val reservation = mock(com.ticketeasy.app.data.model.TicketReservation::class.java)
        `when`(repository.getReservationByTicketId(ticketId)).thenReturn(reservation)
        
        viewModel.loadTicketDetails(ticketId)
        testDispatcher.scheduler.advanceUntilIdle()
        
        val state = viewModel.uiState.value
        assertEquals(reservation, state.ticketReservation)
        assertNull(state.error)
    }
}
