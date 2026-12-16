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
package cherry.mastersmith.common.observability;

import java.lang.reflect.AccessibleObject;
import java.lang.reflect.Method;
import org.aopalliance.intercept.MethodInvocation;
import org.springframework.util.ClassUtils;

/**
 * 引数と戻り値を、宣言の型で判断して一律に伏せ字にする追跡の処理（3巡目 伏せ字）。
 *
 * <p>そのまま出すのは、宣言の型がプリミティブ・その包む型（{@code Long}・{@code Integer}・{@code Boolean} など）・列挙のときと、値が
 * {@code null} のときだけ。戻り値の {@code void} も今までどおり {@code void} と出る。それ以外（文字列・record・コレクション・
 * {@code Optional}・{@code Object} など）は、値の文字列化（{@code toString}）を呼ばずに {@code 型の単純名[***]} にする。型の名前は値の
 * 実際のクラスの単純名（結果の型の種類が分かるように）で、無名のクラスなど単純名が空のときは宣言の型の単純名にする。{@code Object} と
 * 宣言した引数に {@code Integer} が入っていても伏せる（業務データの値が {@code Object} で渡りうるため）。列挙は {@link Enum#name()} で出す
 * （列挙が {@code toString} を上書きしていても、その文字列を使わない）。
 *
 * <p>例外の出し方（{@code $[exception]}）と、行の排他の失敗の扱いは {@link LockFailureSafeTraceInterceptor} のまま変えない。文言の設定
 * （{@code mastersmith.trace.*}）も変えない。
 */
public class MaskingTraceInterceptor extends LockFailureSafeTraceInterceptor {

    private static final long serialVersionUID = 1L;

    /** 伏せた値の印（型の名前の後ろに付ける）。 */
    static final String MASK = "[***]";

    @Override
    protected String replacePlaceholders(
            String message,
            MethodInvocation methodInvocation,
            Object returnValue,
            Throwable throwable,
            long invocationTime) {
        Object shownReturnValue = returnValue == null
                ? null
                : new Shown(render(methodInvocation.getMethod().getReturnType(), returnValue));
        return super.replacePlaceholders(
                message, new MaskedInvocation(methodInvocation), shownReturnValue, throwable, invocationTime);
    }

    /**
     * 1つの値を、宣言の型で判断して追跡の文字にする。
     *
     * @param declaredType 宣言の型（引数の型か戻り値の型）
     * @param value 値
     * @return そのまま出す型なら値の文字、{@code null} なら {@code null}、それ以外は {@code 型の単純名[***]}
     */
    static String render(Class<?> declaredType, Object value) {
        if (value == null) {
            return "null";
        }
        if (value instanceof Enum<?> constant && Enum.class.isAssignableFrom(declaredType)) {
            return constant.name();
        }
        if (ClassUtils.isPrimitiveOrWrapper(declaredType)) {
            return String.valueOf(value);
        }
        return typeName(declaredType, value) + MASK;
    }

    /** 値の実際のクラスの単純名。空（無名のクラスなど）なら宣言の型の単純名。 */
    private static String typeName(Class<?> declaredType, Object value) {
        String simpleName = value.getClass().getSimpleName();
        return simpleName.isEmpty() ? declaredType.getSimpleName() : simpleName;
    }

    /** 追跡の文字にした値（文字列化でその文字をそのまま返す）。 */
    private record Shown(String text) {

        @Override
        public String toString() {
            return text;
        }
    }

    /** 引数だけを伏せ字にした呼び出しの見え方。ほかは元の呼び出しにそのまま任せる（{@link #proceed()} は呼ばれない）。 */
    private static final class MaskedInvocation implements MethodInvocation {

        private final MethodInvocation delegate;

        MaskedInvocation(MethodInvocation delegate) {
            this.delegate = delegate;
        }

        @Override
        public Method getMethod() {
            return delegate.getMethod();
        }

        @Override
        public Object[] getArguments() {
            Object[] arguments = delegate.getArguments();
            Class<?>[] declaredTypes = delegate.getMethod().getParameterTypes();
            Object[] shown = new Object[arguments.length];
            for (int i = 0; i < arguments.length; i++) {
                // 引数の数と宣言の数がずれる（可変長の引数を展開した呼び出しなど）ときは、宣言の型が分からないため Object として伏せる。
                Class<?> declaredType = i < declaredTypes.length ? declaredTypes[i] : Object.class;
                shown[i] = new Shown(render(declaredType, arguments[i]));
            }
            return shown;
        }

        @Override
        public Object proceed() {
            throw new UnsupportedOperationException("追跡の文字の組み立てでは呼び出しを進めない");
        }

        @Override
        public Object getThis() {
            return delegate.getThis();
        }

        @Override
        public AccessibleObject getStaticPart() {
            return delegate.getStaticPart();
        }
    }
}
