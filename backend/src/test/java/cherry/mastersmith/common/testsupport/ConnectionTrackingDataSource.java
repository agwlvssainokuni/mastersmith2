/*
 * Copyright 2026 agwlvssainokuni
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package cherry.mastersmith.common.testsupport;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.sql.DataSource;
import org.springframework.jdbc.datasource.DelegatingDataSource;

/**
 * 接続を借りた・返したことを数えるテストだけの包みの土台。本番のコードは変えない。
 *
 * <p>接続を借りるたびに、借りたスレッドで {@link #borrowed()} を呼び、返した後始末をその接続の {@code close} の最初の1回で呼ぶ
 * （同じ接続を2回閉じても1回だけ数える）。何をどう数えるかは、使う側の包み（{@code businessdata/testsupport/CountingDataSource}・
 * {@code navigation/testsupport/ConnectionCountingDataSource}・{@link ConnectionHoldRecorder}）が決める。もとは前の2つに同じ包みの仕組みを
 * 写していた。
 */
public abstract class ConnectionTrackingDataSource extends DelegatingDataSource {

    /**
     * 包む。
     *
     * @param target 本物の接続を貸す部品
     */
    protected ConnectionTrackingDataSource(DataSource target) {
        super(target);
    }

    @Override
    public Connection getConnection() throws SQLException {
        return track(super.getConnection());
    }

    @Override
    public Connection getConnection(String username, String password) throws SQLException {
        return track(super.getConnection(username, password));
    }

    /**
     * 接続を借りたときに、借りたスレッドで呼ぶ。
     *
     * @return その接続を返したとき（{@code close} の最初の1回）に呼ぶ後始末
     */
    protected abstract Runnable borrowed();

    private Connection track(Connection connection) {
        Runnable onRelease = borrowed();
        AtomicBoolean closed = new AtomicBoolean();
        InvocationHandler handler = (proxy, method, args) -> {
            if ("close".equals(method.getName()) && closed.compareAndSet(false, true)) {
                onRelease.run();
            }
            try {
                return method.invoke(connection, args);
            } catch (InvocationTargetException e) {
                throw e.getCause();
            }
        };
        return (Connection) Proxy.newProxyInstance(
                ConnectionTrackingDataSource.class.getClassLoader(), new Class<?>[] {Connection.class}, handler);
    }
}
