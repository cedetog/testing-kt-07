import asyncio

from aiohttp import ClientSession
import aiosqlite
import pytest


@pytest.mark.asyncio
async def test_future_returns_value(event_loop):
    future=event_loop.create_future()
    event_loop.call_soon(future.set_result,42)
    assert await future==42


@pytest.mark.asyncio
async def test_future_delivers_exception(event_loop):
    future=event_loop.create_future()
    event_loop.call_soon(future.set_exception,ValueError("validation"))
    with pytest.raises(ValueError,match="validation"):
        await future


@pytest.mark.asyncio
async def test_json_request(event_loop):
    assert event_loop is asyncio.get_running_loop()
    async with ClientSession(trust_env=True) as session:
        async with session.get("https://dog.ceo/api/breeds/list/all") as answer:
            assert answer.status==200
            payload=await answer.json()
            assert payload["status"]=="success"
            assert isinstance(payload["message"]["hound"],list)


@pytest.mark.asyncio
async def test_insert_then_select(tmp_path):
    async with aiosqlite.connect(tmp_path/"island.db") as db:
        await db.execute("CREATE TABLE snapshots(day integer PRIMARY KEY, foxes integer)")
        await db.execute("INSERT INTO snapshots VALUES (?,?)",(1,2))
        await db.commit()
        async with db.execute("SELECT foxes FROM snapshots WHERE day=?",(1,)) as cursor:
            assert await cursor.fetchone()==(2,)


@pytest.mark.asyncio
async def test_coroutine_on_worker_thread():
    owner=asyncio.get_running_loop()
    async def worker():
        assert asyncio.get_running_loop() is not owner
        return 42
    assert await asyncio.to_thread(lambda: asyncio.run(worker()))==42
